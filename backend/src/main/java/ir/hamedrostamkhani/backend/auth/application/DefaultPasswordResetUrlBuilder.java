package ir.hamedrostamkhani.backend.auth.application;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
@RequiredArgsConstructor
public class DefaultPasswordResetUrlBuilder
        implements PasswordResetUrlBuilder {

    @Value("${app.url}")
    private String applicationUrl;

    @Override
    public String buildPasswordResetUrl(String token) {
        return buildUrl("/auth/reset-password", token);
    }

    @Override
    public String buildSuperAdminRecoveryUrl(String token) {
        return buildUrl("/auth/recovery-reset", token);
    }

    private String buildUrl(String path, String token) {
        return UriComponentsBuilder
                .fromUriString(applicationUrl)
                .path(path)
                .queryParam("token", token)
                .build()
                .toUriString();
    }
}
