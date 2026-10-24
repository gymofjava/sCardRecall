package ir.hamedrostamkhani.backend.audit.config;

import ir.hamedrostamkhani.backend.auth.application.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AuditorAwareImpl implements AuditorAware<Long> {

    private final CurrentUserProvider currentUserProvider;

    @Override
    public Optional<Long> getCurrentAuditor() {
        try {
            return Optional.of(currentUserProvider.getCurrentUserId());
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
