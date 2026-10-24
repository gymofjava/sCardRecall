package ir.hamedrostamkhani.backend.auth.schedule;

import ir.hamedrostamkhani.backend.auth.domain.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class RefreshTokenCleanupJob {

    private final RefreshTokenRepository refreshTokenRepository;

    // Every 12 hours at minute 0
    @Scheduled(cron = "0 0 0/12 * * *")
    @Transactional
    public void cleanupExpiredTokens() {
        int deletedRefreshTokens = refreshTokenRepository
                .deleteExpiredOrRevoked(LocalDateTime.now());

        log.info(
                "RefreshToken cleanup completed. Deleted refresh tokens: {} ",
                deletedRefreshTokens
        );
    }
}