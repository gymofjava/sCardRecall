package ir.hamedrostamkhani.backend.bootstrap;

import ir.hamedrostamkhani.backend.user.domain.model.User;
import ir.hamedrostamkhani.backend.user.domain.model.UserAccount;
import ir.hamedrostamkhani.backend.user.domain.model.AccountStatus;
import ir.hamedrostamkhani.backend.user.domain.model.Role;
import ir.hamedrostamkhani.backend.user.domain.repository.UserAccountRepository;
import ir.hamedrostamkhani.backend.user.domain.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class SuperAdminBootstrap {

    private final UserRepository userRepository;
    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final SuperAdminProperties properties;

    @PostConstruct
    @Transactional
    public void initialize() {

        long count =
                userAccountRepository
                        .countByRole(Role.SUPER_ADMIN);

        if (count > 1) {
            throw new IllegalStateException(
                    "Database contains more than one SUPER_ADMIN"
            );
        }

        if (count == 1) {
            return;
        }

        if (userAccountRepository.existsByEmail(properties.getEmail())) {
            throw new IllegalStateException(
                    "Configured SUPER_ADMIN email already belongs to another role"
            );
        }

        User user = User.builder()
                .firstName(properties.getFirstName())
                .lastName(properties.getLastName())
                .build();

        UserAccount account = UserAccount.builder()
                .email(properties.getEmail().trim().toLowerCase())
                .password(passwordEncoder.encode(properties.getPassword()))
                .role(Role.SUPER_ADMIN)
                .status(AccountStatus.ACTIVE)
                .user(user)
                .build();

        user.setAccount(account);

        userRepository.save(user);
    }
}