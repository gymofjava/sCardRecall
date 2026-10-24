package ir.hamedrostamkhani.backend.auth.application;

import ir.hamedrostamkhani.backend.audit.application.AuditService;
import ir.hamedrostamkhani.backend.auth.presentation.dto.request.*;
import ir.hamedrostamkhani.backend.auth.presentation.dto.response.PasswordResetDTO;
import ir.hamedrostamkhani.backend.auth.presentation.dto.response.RefreshTokenRotationResult;
import ir.hamedrostamkhani.backend.auth.exception.*;
import ir.hamedrostamkhani.backend.auth.presentation.dto.response.AuthResponse;
import ir.hamedrostamkhani.backend.auth.domain.model.RefreshToken;
import ir.hamedrostamkhani.backend.auth.handlers.ChangePasswordHandler;
import ir.hamedrostamkhani.backend.auth.handlers.ResetPasswordTokenHandler;
import ir.hamedrostamkhani.backend.notification.application.NotificationService;
import ir.hamedrostamkhani.backend.notification.factory.AuthEmailFactory;
import ir.hamedrostamkhani.backend.user.domain.model.User;
import ir.hamedrostamkhani.backend.user.domain.model.UserAccount;
import ir.hamedrostamkhani.backend.user.domain.model.AccountStatus;
import ir.hamedrostamkhani.backend.audit.domain.model.AuditAction;
import ir.hamedrostamkhani.backend.user.domain.model.Role;
import ir.hamedrostamkhani.backend.user.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserAccountService userAccountService;
    private final LoginAttemptService loginAttemptService;
    private final RefreshTokenService refreshTokenService;
    private final PasswordResetTokenService passwordResetTokenService;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetUrlBuilder passwordResetUrlBuilder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final AuditService auditService;
    private final NotificationService notificationService;

    @Transactional
    public void register(RegisterRequest request) {

        if (userAccountService.emailExists(request.email())) {
            throw new EmailAlreadyExistsException("This email address cannot be used for registration. Please contact support if you need assistance.");
        }

        User user = User.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .build();

        UserAccount account = UserAccount.builder()
                .email(request.email().trim().toLowerCase())
                .password(
                        passwordEncoder.encode(
                                request.password()
                        )
                )
                .role(Role.USER)
                .status(AccountStatus.PENDING)
                .user(user)
                .build();

        user.setAccount(account);

        User saved = userRepository.save(user);

        auditService.log(
                saved.getId(),
                AuditAction.USER_REGISTERED,
                User.class.getSimpleName(),
                saved.getId(),
                null,
                "Self registration"
        );

        notificationService.schedule(
                AuthEmailFactory.registration(
                        user.getId(),
                        account.getEmail(),
                        account.getId().toString(),
                        user.getFirstName(),
                        user.getLastName()
                )
        );
    }

    public AuthResponse login(LoginRequest request, String ipAddress) {
        UserAccount account = userAccountService
                .findNotDeletedUser(request.email())
                .orElseThrow(
                        () -> new AuthenticationException("Invalid email or password")
                );

        validateAccountStatus(account);

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.email(),
                            request.password()
                    )
            );

        } catch (BadCredentialsException e) {

            loginAttemptService
                    .handleFailedLogin(account.getId(), ipAddress);

            throw new AuthenticationException("Invalid email or password");
        }

        loginAttemptService
                .handleSuccessfulLogin(account.getId());

        User user = account.getUser();

        String accessToken = jwtTokenService
                .generateAccessToken(user);

        String refreshToken = refreshTokenService
                .generateAndSaveRefreshToken(user);

        auditService.log(
                user.getId(),
                AuditAction.LOGIN_SUCCESS,
                UserAccount.class.getSimpleName(),
                account.getId(),
                ipAddress,
                null
        );

        return new AuthResponse(
                accessToken,
                refreshToken
        );
    }

    public void logout(String refreshToken, String ipAddress) {

        refreshTokenService
                .revokeByRawToken(refreshToken)
                .ifPresent(token -> {
                    auditService.log(
                            token.getUser().getId(),
                            AuditAction.LOGOUT,
                            RefreshToken.class.getSimpleName(),
                            token.getId(),
                            ipAddress,
                            null
                    );
                });
    }

    public AuthResponse refresh(String oldRefreshToken) {

        RefreshTokenRotationResult rotationResult = refreshTokenService
                .rotate(oldRefreshToken);

        String newAccessToken = jwtTokenService
                .generateAccessToken(rotationResult.user());

        return new AuthResponse(
                newAccessToken,
                rotationResult.refreshToken()
        );
    }

    public void changePassword(Long userId, ChangePasswordRequest request) {
        String encodedPassword =
                passwordEncoder.encode(request.newPassword());

        ChangePasswordHandler handler = new ChangePasswordHandler(
                refreshTokenService,
                auditService,
                notificationService
        ) {
            @Override
            public void validate(UserAccount account) {
                validateAccountStatus(account);

                if (!passwordEncoder.matches(
                        request.currentPassword(),
                        account.getPassword())
                ) {
                    throw new InvalidPasswordException("Current password is incorrect");
                }
            }
        };

        userAccountService.changePassword(userId, encodedPassword, handler);
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request, String ipAddress) {
        userAccountService
                .findNotDeletedUser(request.email())
                .ifPresent(account -> {

                    User user = account.getUser();

                    if (!canResetPassword(account)) {
                        return;
                    }

                    PasswordResetDTO passwordResetDTO = passwordResetTokenService
                            .saveOrGetPasswordResetToken(user);

                    auditService.log(
                            user.getId(),
                            AuditAction.PASSWORD_RESET_REQUESTED,
                            UserAccount.class.getSimpleName(),
                            account.getId(),
                            ipAddress,
                            null
                    );

                    if (passwordResetDTO.rawToken() != null) {
                        String resetUrl = passwordResetUrlBuilder
                                .buildPasswordResetUrl(
                                        passwordResetDTO.rawToken()
                                );
                        notificationService.schedule(
                                AuthEmailFactory.forgotPassword(
                                        user.getId(),
                                        account.getEmail(),
                                        passwordResetDTO.id().toString(),
                                        resetUrl,
                                        passwordResetDTO.expiresAt()
                                )
                        );
                    }
                });
    }

    public void resetPassword(ResetPasswordRequest request) {
        String encodedPassword = passwordEncoder.encode(request.newPassword());

        ResetPasswordTokenHandler handler = new ResetPasswordTokenHandler(
                refreshTokenService,
                auditService,
                notificationService
        ) {
            @Override
            public void validate(User user) {
                AccountStatus status = user.getAccount().getStatus();

                if (status == AccountStatus.PENDING) {
                    throw new AccountPendingException(
                            "Account is pending approval"
                    );
                }

                if (status == AccountStatus.DISABLED) {
                    throw new AccountDisabledException(
                            "Account is disabled"
                    );
                }
            }
        };

        passwordResetTokenService
                .resetAccountByPasswordToken(
                        request.token(),
                        encodedPassword,
                        handler
                );
    }

    @Transactional
    public void recoverSuperAdmin(String ipAddress) {
        userAccountService
                .findTheLockedSuperAdmin()
                .ifPresent(account -> {

                    User user = account.getUser();

                    PasswordResetDTO passwordResetDTO = passwordResetTokenService
                            .saveOrGetPasswordResetToken(user);

                    auditService.log(
                            user.getId(),
                            AuditAction.PASSWORD_RESET_REQUESTED,
                            UserAccount.class.getSimpleName(),
                            account.getId(),
                            ipAddress,
                            null
                    );

                    if (passwordResetDTO.rawToken() != null) {
                        String resetUrl = passwordResetUrlBuilder
                                .buildSuperAdminRecoveryUrl(
                                        passwordResetDTO.rawToken()
                                );
                        notificationService.schedule(
                                AuthEmailFactory.forgotPassword(
                                        user.getId(),
                                        account.getEmail(),
                                        passwordResetDTO.id().toString(),
                                        resetUrl,
                                        passwordResetDTO.expiresAt()
                                )
                        );
                    }
                });
    }

    public void resetSuperAdmin(ResetPasswordRequest request) {
        String encodedPassword = passwordEncoder.encode(request.newPassword());

        ResetPasswordTokenHandler handler = new ResetPasswordTokenHandler(
                refreshTokenService,
                auditService,
                notificationService
        ) {
            @Override
            public void validate(User user) {
                // nothing to validate
            }
        };

        passwordResetTokenService
                .resetAccountByPasswordToken(
                        request.token(),
                        encodedPassword,
                        handler
                );
    }

    private void validateAccountStatus(UserAccount account) {

        switch (account.getStatus()) {

            case PENDING -> throw new AccountPendingException(
                    "Account is pending approval"
            );

            case DISABLED -> throw new AccountDisabledException(
                    "Account is disabled"
            );

            case LOCKED -> throw new AccountLockedException(
                    "Account is locked. You can reset your password if you have forgotten"
            );
        }
    }

    private boolean canResetPassword(UserAccount account) {
        return account.getStatus() == AccountStatus.ACTIVE ||
                account.getStatus() == AccountStatus.LOCKED;
    }
}