package ir.hamedrostamkhani.backend.auth.config;

import ir.hamedrostamkhani.backend.auth.application.SecurityUser;
import ir.hamedrostamkhani.backend.user.domain.model.Role;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;


@Component
public class JwtAuthenticationConverter
        implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Long userId = parseUserId(jwt.getSubject());
        String email = getRequiredClaim(jwt, "email");
        Role role = parseRole(getRequiredClaim(jwt, "role"));

        SecurityUser securityUser = new SecurityUser(
                userId,
                email,
                null,
                role,
                null
        );

        return new UsernamePasswordAuthenticationToken(
                securityUser,
                null,
                securityUser.getAuthorities()
        );
    }

    private Long parseUserId(String subject) {
        requireValue(subject, "subject");

        try {
            return Long.valueOf(subject);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "JWT subject must contain a valid user ID",
                    e
            );
        }
    }

    private Role parseRole(String roleValue) {
        try {
            return Role.valueOf(roleValue);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "JWT contains an invalid role",
                    e
            );
        }
    }

    private String getRequiredClaim(Jwt jwt, String claimName) {
        String claim = jwt.getClaimAsString(claimName);
        requireValue(claim, claimName);
        return claim;
    }

    private void requireValue(String value, String claimName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "JWT " + claimName + " is missing"
            );
        }
    }
}