package ir.hamedrostamkhani.backend.auth.application;

import ir.hamedrostamkhani.backend.auth.handlers.ChangePasswordHandler;
import ir.hamedrostamkhani.backend.user.domain.model.AccountStatus;
import ir.hamedrostamkhani.backend.user.domain.model.User;
import ir.hamedrostamkhani.backend.user.domain.model.UserAccount;
import ir.hamedrostamkhani.backend.user.exception.UserNotFoundException;
import ir.hamedrostamkhani.backend.user.application.handler.CreateUserHandler;
import ir.hamedrostamkhani.backend.user.domain.repository.UserAccountRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@AllArgsConstructor
public class UserAccountService {

    private UserAccountRepository userAccountRepository;

    public boolean emailExists(String email) {
        return userAccountRepository.existsByEmail(email.trim().toLowerCase());
    }
    
    public Optional<UserAccount> findNotDeletedUser(String email) {
        return userAccountRepository
                .findNotDeletedUserByEmail(email);
    }

    public Optional<UserAccount> findTheLockedSuperAdmin() {
        return userAccountRepository
                .findTheLockedSuperAdmin();
    }

    @Transactional
    public void changePassword(
            Long userId,
            String encodedPassword,
            ChangePasswordHandler handler
    ) {
        UserAccount account = userAccountRepository
                .findByIdAndUserNotDeleted(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        handler.validate(account);

        account.setPassword(encodedPassword);

        handler.afterReset(account.getUser());
    }
    
    @Transactional
    public User createUserAccount(
            String firstName,
            String lastName,
            String avatar,
            String email,
            CreateUserHandler.GeneratedPassword generatedPassword,
            CreateUserHandler handler
    ) {
        User initiatedUser = handler.createUser(
                firstName,
                lastName,
                avatar
        );
        
        UserAccount account = UserAccount.builder()
                .email(email.trim().toLowerCase())
                .password(generatedPassword.encoded())
                .status(AccountStatus.ACTIVE)
                .user(initiatedUser)
                .build();
        
        handler.setRole(account);

        initiatedUser.setAccount(account);

        User savedUser = handler.saveUser(initiatedUser);

        handler.afterUserCreated(savedUser, generatedPassword.raw());
        
        return savedUser; 
    }
}
