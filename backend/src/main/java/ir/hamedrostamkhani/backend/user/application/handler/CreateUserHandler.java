package ir.hamedrostamkhani.backend.user.application.handler;

import ir.hamedrostamkhani.backend.user.domain.model.User;
import ir.hamedrostamkhani.backend.user.domain.model.UserAccount;
import ir.hamedrostamkhani.backend.user.domain.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

@AllArgsConstructor
public abstract class CreateUserHandler {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    public User createUser(
            String firstName,
            String lastName,
            String avatar
    ) {
        return User.builder()
                .firstName(firstName)
                .lastName(lastName)
                .avatar(avatar)
                .build();
    }
    
    public GeneratedPassword generatePasswordCredentials() {
        String rawPassword = UUID.randomUUID().toString();
        String encodedPassword = passwordEncoder.encode(rawPassword);

        return new GeneratedPassword(
                rawPassword,
                encodedPassword
        );
    }
    
    public abstract void setRole(UserAccount account);

    public User saveUser(User user) {
        return userRepository.save(user);
    }

    public abstract void afterUserCreated(User savedUser, String rawPassword);

    public record GeneratedPassword(String raw, String encoded) {}
}
