package ir.hamedrostamkhani.backend.user.application;

import ir.hamedrostamkhani.backend.audit.application.AuditService;
import ir.hamedrostamkhani.backend.audit.application.SoftDeleteService;
import ir.hamedrostamkhani.backend.auth.application.UserAccountService;
import ir.hamedrostamkhani.backend.auth.exception.EmailAlreadyExistsException;
import ir.hamedrostamkhani.backend.auth.exception.InvalidAccountOperationException;
import ir.hamedrostamkhani.backend.notification.application.NotificationService;
import ir.hamedrostamkhani.backend.notification.factory.UserEmailFactory;
import ir.hamedrostamkhani.backend.user.presentation.dto.request.CreateAdminRequest;
import ir.hamedrostamkhani.backend.user.presentation.dto.request.CreateUserRequest;
import ir.hamedrostamkhani.backend.user.presentation.dto.request.UpdateUserRequest;
import ir.hamedrostamkhani.backend.user.presentation.dto.response.UserResponse;
import ir.hamedrostamkhani.backend.user.presentation.dto.response.UserSummaryResponse;
import ir.hamedrostamkhani.backend.user.domain.model.User;
import ir.hamedrostamkhani.backend.user.domain.model.UserAccount;
import ir.hamedrostamkhani.backend.user.domain.model.AccountStatus;
import ir.hamedrostamkhani.backend.audit.domain.model.AuditAction;
import ir.hamedrostamkhani.backend.user.domain.model.DeletionFilter;
import ir.hamedrostamkhani.backend.user.domain.model.Role;
import ir.hamedrostamkhani.backend.user.exception.SuperAdminOperationException;
import ir.hamedrostamkhani.backend.user.exception.UserNotFoundException;
import ir.hamedrostamkhani.backend.user.application.handler.CreateUserHandler;
import ir.hamedrostamkhani.backend.user.domain.repository.UserRepository;
import ir.hamedrostamkhani.backend.user.application.specification.UserSpecifications;
import ir.hamedrostamkhani.backend.auth.application.CurrentUserProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final UserAccountService userAccountService;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;
    private final NotificationService notificationService;
    private final CurrentUserProvider currentUserProvider;
    private final SoftDeleteService softDeleteService;

    public UserResponse createUser(CreateUserRequest request) {

        validateEmail(request.email());

        CreateUserHandler handler = new CreateUserHandler(
                userRepository,
                passwordEncoder
        ) {
            @Override
            public void setRole(UserAccount account) {
                account.setRole(Role.USER);
            }

            @Override
            public void afterUserCreated(User savedUser, String rawPassword) {
                auditService.log(
                        currentUserProvider.getCurrentUserId(),
                        AuditAction.USER_CREATED,
                        User.class.getSimpleName(),
                        savedUser.getId(),
                        null,
                        null
                );

                notificationService.schedule(
                        UserEmailFactory.createUser(
                                savedUser.getId(),
                                savedUser.getAccount().getEmail(),
                                savedUser.getId().toString(),
                                savedUser.getFirstName(),
                                savedUser.getLastName(),
                                rawPassword
                        )
                );
            }
        };

        CreateUserHandler.GeneratedPassword generatedPassword =
                handler.generatePasswordCredentials();

        User SavedUser = userAccountService
                .createUserAccount(
                        request.firstName(), request.lastName(), request.avatar(),
                        request.email(),
                        generatedPassword,
                        handler
                );

        return toResponse(SavedUser);
    }

    public UserResponse createAdmin(CreateAdminRequest request) {

        validateEmail(request.email());

        CreateUserHandler handler = new CreateUserHandler(
                userRepository,
                passwordEncoder
        ) {
            @Override
            public void setRole(UserAccount account) {
                account.setRole(Role.ADMIN);
            }

            @Override
            public void afterUserCreated(User savedAdmin, String rawPassword) {
                auditService.log(
                        currentUserProvider.getCurrentUserId(),
                        AuditAction.ADMIN_CREATED,
                        User.class.getSimpleName(),
                        savedAdmin.getId(),
                        null,
                        null
                );

                notificationService.schedule(
                        UserEmailFactory.createAdmin(
                                savedAdmin.getId(),
                                savedAdmin.getAccount().getEmail(),
                                savedAdmin.getId().toString(),
                                savedAdmin.getFirstName(),
                                savedAdmin.getLastName()
                        )
                );
            }
        };

        CreateUserHandler.GeneratedPassword generatedPassword =
                new CreateUserHandler.GeneratedPassword(
                        request.password(),
                        passwordEncoder.encode(request.password())
                );

        User savedAdmin = userAccountService
                .createUserAccount(
                        request.firstName(), request.lastName(), request.avatar(),
                        request.email(),
                        generatedPassword,
                        handler
                );

        return toResponse(savedAdmin);
    }

    public UserResponse getUser(Long id) {

        return toResponse(findUser(id));
    }

    @Transactional(readOnly = true)
    public Page<UserSummaryResponse> getUsers(
            Pageable pageable,
            AccountStatus status,
            Role role,
            DeletionFilter deletionFilter
    ) {
        Specification<User> specification =
                Specification.allOf(
                        UserSpecifications.hasStatus(status),
                        UserSpecifications.hasRole(role),
                        UserSpecifications.hasDeletionState(deletionFilter)
                );

        return userRepository
                .findAll(specification, pageable)
                .map(this::toSummary);
    }

    @Transactional(readOnly = true)
    public long countUsers(
            AccountStatus status,
            Role role,
            DeletionFilter deletionFilter
    ) {
        Specification<User> specification =
                Specification.allOf(
                        UserSpecifications.hasStatus(status),
                        UserSpecifications.hasRole(role),
                        UserSpecifications.hasDeletionState(
                                deletionFilter
                        )
                );

        return userRepository.count(specification);
    }

    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {

        User user = findUser(id);

        UserAccount account = user.getAccount();

        if (!account.getEmail().equalsIgnoreCase(request.email())) {

            validateEmail(request.email());

            account.setEmail(
                    request.email()
                            .trim()
                            .toLowerCase()
            );
        }

        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setAvatar(request.avatar());

        auditService.log(
                currentUserProvider.getCurrentUserId(),
                AuditAction.USER_UPDATED,
                User.class.getSimpleName(),
                id,
                null,
                null
        );

        return toResponse(user);
    }

    @Transactional
    public void approveUser(Long id) {

        User user = findUser(id);

        UserAccount account = user.getAccount();

        if (account.getStatus() != AccountStatus.PENDING) {
            throw new InvalidAccountOperationException(
                    "Only pending accounts can be approved"
            );
        }

        account.setStatus(AccountStatus.ACTIVE);

        auditService.log(
                currentUserProvider.getCurrentUserId(),
                AuditAction.USER_APPROVED,
                User.class.getSimpleName(),
                id,
                null,
                null
        );

        notificationService.schedule(
                UserEmailFactory.approveUser(
                        user.getId(),
                        account.getEmail(),
                        UUID.randomUUID().toString()
                )
        );
    }

    @Transactional
    public void disable(Long id) {

        User user = findUser(id);
        UserAccount account = user.getAccount();

        account.setStatus(AccountStatus.DISABLED);

        auditService.log(
                currentUserProvider.getCurrentUserId(),
                AuditAction.USER_DISABLED,
                User.class.getSimpleName(),
                id,
                null,
                null
        );

        notificationService.schedule(
                UserEmailFactory.disableAccount(
                        user.getId(),
                        account.getEmail(),
                        UUID.randomUUID().toString()
                )
        );
    }

    @Transactional
    public void enable(Long id) {

        User user = findUser(id);

        UserAccount account = user.getAccount();

        account.setStatus(AccountStatus.ACTIVE);

        account.setFailedLoginAttempts(0);

        account.setLockedAt(null);

        auditService.log(
                currentUserProvider.getCurrentUserId(),
                AuditAction.USER_ENABLED,
                User.class.getSimpleName(),
                id,
                null,
                null
        );

        notificationService.schedule(
                UserEmailFactory.enableAccount(
                        user.getId(),
                        account.getEmail(),
                        UUID.randomUUID().toString()
                )
        );
    }

    @Transactional
    public void promoteToAdmin(Long id) {

        User user = findUser(id);

        UserAccount account = user.getAccount();

        if (account.getRole() != Role.USER) {
            throw new InvalidAccountOperationException(
                    "Only USER accounts can be promoted"
            );
        }

        account.setRole(Role.ADMIN);

        auditService.log(
                currentUserProvider.getCurrentUserId(),
                AuditAction.ADMIN_PROMOTED,
                User.class.getSimpleName(),
                id,
                null,
                null
        );

        notificationService.schedule(
                UserEmailFactory.promoteUser(
                        user.getId(),
                        account.getEmail(),
                        UUID.randomUUID().toString()
                )
        );
    }

    @Transactional
    public void demoteToUser(Long id) {

        User user = findUser(id);

        UserAccount account = user.getAccount();

        if (account.getRole() != Role.ADMIN) {
            throw new InvalidAccountOperationException(
                    "Only ADMIN accounts can be demoted"
            );
        }

        account.setRole(Role.USER);

        auditService.log(
                currentUserProvider.getCurrentUserId(),
                AuditAction.ADMIN_DEMOTED,
                User.class.getSimpleName(),
                id,
                null,
                null
        );

        notificationService.schedule(
                UserEmailFactory.demoteAdmin(
                        user.getId(),
                        account.getEmail(),
                        UUID.randomUUID().toString()
                )
        );
    }

    @Transactional
    public void softDelete(Long id) {

        User user = findUser(id);

        validateNotSuperAdmin(user);

        softDeleteService.delete(
                user,
                currentUserProvider.getCurrentUserId()
        );

        auditService.log(
                currentUserProvider.getCurrentUserId(),
                AuditAction.USER_OR_ADMIN_DELETED,
                User.class.getSimpleName(),
                id,
                null,
                null
        );
    }

    @Transactional
    public void restore(Long id) {

        User user = userRepository
                .findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        validateNotSuperAdmin(user);

        softDeleteService.restore(user);

        auditService.log(
                currentUserProvider.getCurrentUserId(),
                AuditAction.USER_OR_ADMIN_RESTORED,
                User.class.getSimpleName(),
                id,
                null,
                null
        );
    }

    private User findUser(Long id) {

        return userRepository
                .findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    private void validateNotSuperAdmin(User user) {

        if (user.getAccount().getRole() == Role.SUPER_ADMIN) {

            throw new SuperAdminOperationException(
                    "User cannot perform this operation"
            );
        }
    }

    private void validateEmail(String email) {
        if (userAccountService.emailExists(email)) {
            throw new EmailAlreadyExistsException("An account with this email already exists");
        }
    }

    private UserResponse toResponse(User user) {

        UserAccount account = user.getAccount();

        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getAvatar(),
                account.getEmail(),
                account.getRole(),
                account.getStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    private UserSummaryResponse toSummary(User user) {

        UserAccount account = user.getAccount();

        return new UserSummaryResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                account.getEmail(),
                account.getRole(),
                account.getStatus()
        );
    }
}