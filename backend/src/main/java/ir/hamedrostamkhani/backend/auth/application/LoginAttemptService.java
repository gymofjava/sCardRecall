package ir.hamedrostamkhani.backend.auth.application;

import ir.hamedrostamkhani.backend.audit.application.AuditService;
import ir.hamedrostamkhani.backend.notification.application.NotificationService;
import ir.hamedrostamkhani.backend.notification.factory.AuthEmailFactory;
import ir.hamedrostamkhani.backend.user.domain.model.AccountStatus;
import ir.hamedrostamkhani.backend.user.domain.model.User;
import ir.hamedrostamkhani.backend.user.domain.model.UserAccount;
import ir.hamedrostamkhani.backend.audit.domain.model.AuditAction;
import ir.hamedrostamkhani.backend.user.domain.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LoginAttemptService {

    // todo: Replace with SettingService.
    private static final int MAX_FAILED_ATTEMPTS = 5;

    private final UserAccountRepository userAccountRepository;
    private final NotificationService notificationService;
    private final AuditService auditService;

    @Transactional
    public void handleFailedLogin(Long accountId, String ipAddress) {

        UserAccount account = userAccountRepository
                .findByIdForUpdate(accountId)
                .orElseThrow();

        LocalDateTime now = LocalDateTime.now();

        int attempts =
                account.getFailedLoginAttempts() + 1;

        account.setFailedLoginAttempts(attempts);
        account.setLastFailedLoginAt(now);

        User user = account.getUser();

        auditService.log(
                user.getId(),
                AuditAction.LOGIN_FAILED,
                UserAccount.class.getSimpleName(),
                account.getId(),
                ipAddress,
                "Failed attempt: " + attempts
        );

        if (attempts < MAX_FAILED_ATTEMPTS) {
            return;
        }

        account.setStatus(AccountStatus.LOCKED);
        account.setLockedAt(now);

        auditService.log(
                user.getId(),
                AuditAction.ACCOUNT_LOCKED,
                UserAccount.class.getSimpleName(),
                account.getId(),
                ipAddress,
                "Maximum failed login attempts reached"
        );

        notificationService.schedule(
                AuthEmailFactory.lockAccount(
                        user.getId(),
                        account.getEmail(),
                        UUID.randomUUID().toString(),
                        account.getLockedAt()
                )
        );
    }

    @Transactional
    public void handleSuccessfulLogin(Long accountId) {

        UserAccount account =
                userAccountRepository.findByIdForUpdate(accountId)
                        .orElseThrow();

        account.setFailedLoginAttempts(0);
        account.setLastFailedLoginAt(null);
        account.setLockedAt(null);
        account.setLastLoginAt(LocalDateTime.now());
    }
}