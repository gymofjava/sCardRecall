package ir.hamedrostamkhani.backend.auth.application;

import ir.hamedrostamkhani.backend.user.domain.model.UserAccount;
import ir.hamedrostamkhani.backend.user.domain.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserAccountRepository userAccountRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        UserAccount account = userAccountRepository
                .findActiveAndNotDeletedUserByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User account not found"
                        )
                );

        return new SecurityUser(
                account.getUser().getId(),
                account.getEmail(),
                account.getPassword(),
                account.getRole(),
                account.getStatus()
        );
    }
}