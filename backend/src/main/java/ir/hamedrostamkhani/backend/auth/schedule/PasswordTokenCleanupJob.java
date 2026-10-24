package ir.hamedrostamkhani.backend.auth.schedule;

import ir.hamedrostamkhani.backend.auth.domain.repository.PasswordResetTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class PasswordTokenCleanupJob {

    private final PasswordResetTokenRepository passwordResetTokenRepository;

    // Every day at 00:00
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void cleanupExpiredTokens() {
        int deletedPasswordResetTokens = passwordResetTokenRepository
                .deleteExpiredOrUsed(LocalDateTime.now());

        log.info(
                "PasswordToken cleanup completed. Deleted password reset tokens: {} ",
                deletedPasswordResetTokens
        );
    }
}