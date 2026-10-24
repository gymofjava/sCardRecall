package ir.hamedrostamkhani.backend.auth.application;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;


@Component
public class SecurityCurrentUserProvider
        implements CurrentUserProvider {

    @Override
    public Long getCurrentUserId() {
        return getSecurityUser().getUserId();
    }

    @Override
    public String getCurrentUserEmail() {
        return getSecurityUser().getEmail();
    }

    @Override
    public boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    private SecurityUser getSecurityUser() {

        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            throw new IllegalStateException(
                    "No authenticated user"
            );
        }

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof SecurityUser securityUser)) {
            throw new IllegalStateException(
                    "Authenticated principal is not a SecurityUser"
            );
        }

        return securityUser;
    }
}