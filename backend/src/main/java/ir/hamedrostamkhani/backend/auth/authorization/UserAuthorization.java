package ir.hamedrostamkhani.backend.auth.authorization;

import ir.hamedrostamkhani.backend.user.domain.model.Role;
import ir.hamedrostamkhani.backend.user.domain.repository.UserRepository;
import ir.hamedrostamkhani.backend.auth.application.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component("userAuthorization")
@RequiredArgsConstructor
public class UserAuthorization {

    private final CurrentUserProvider currentUserProvider;
    private final UserRepository userRepository;

    public boolean canUpdate(Authentication authentication, Long targetUserId) {
        return canGetOrUpdate(authentication, targetUserId);
    }

    public boolean canGetInfo(Authentication authentication, Long targetUserId) {
        return canGetOrUpdate(authentication, targetUserId);
    }

    public boolean canEnable(Authentication authentication, Long targetUserId) {
        return canEnableOrDisable(authentication, targetUserId);
    }

    public boolean canDisable(Authentication authentication, Long targetUserId) {
        return canEnableOrDisable(authentication, targetUserId);
    }

    private boolean canGetOrUpdate(Authentication authentication, Long targetUserId) {
        Long currentUserId = currentUserProvider.getCurrentUserId();

        if (authentication.getAuthorities().stream()
                .anyMatch(a ->
                        Objects.equals(a.getAuthority(), "ROLE_" + Role.SUPER_ADMIN))
        ) {

            return true;
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a ->
                        Objects.equals(a.getAuthority(), "ROLE_" + Role.ADMIN))
        ) {
            boolean isSelf = currentUserId.equals(targetUserId);
            boolean isTargetRegularUser = userRepository.existsByIdAndAccount_RoleAndDeletedAtIsNull(
                    targetUserId,
                    Role.USER
            );

            return isSelf || isTargetRegularUser;
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a ->
                        Objects.equals(a.getAuthority(), "ROLE_" + Role.USER))
        ) {

            return currentUserId.equals(targetUserId);
        }

        return false;
    }

    private boolean canEnableOrDisable(Authentication authentication, Long targetUserId) {
        Long currentUserId = currentUserProvider.getCurrentUserId();

        if (currentUserId.equals(targetUserId))
            return false;

        if (authentication.getAuthorities().stream()
                .anyMatch(a ->
                        Objects.equals(a.getAuthority(), "ROLE_" + Role.SUPER_ADMIN))
        ) {
            return true;
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a ->
                        Objects.equals(a.getAuthority(), "ROLE_" + Role.ADMIN))
        ) {
            return userRepository.existsByIdAndAccount_RoleAndDeletedAtIsNull(
                    targetUserId,
                    Role.USER
            );
        }

        return false;
    }
}