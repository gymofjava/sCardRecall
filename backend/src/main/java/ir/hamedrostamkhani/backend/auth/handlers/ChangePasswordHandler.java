package ir.hamedrostamkhani.backend.auth.handlers;

import ir.hamedrostamkhani.backend.audit.application.AuditService;
import ir.hamedrostamkhani.backend.audit.domain.model.AuditAction;
import ir.hamedrostamkhani.backend.auth.application.RefreshTokenService;
import ir.hamedrostamkhani.backend.notification.application.NotificationService;
import ir.hamedrostamkhani.backend.notification.factory.AuthEmailFactory;
import ir.hamedrostamkhani.backend.user.domain.model.User;
import ir.hamedrostamkhani.backend.user.domain.model.UserAccount;

import java.util.UUID;

public abstract class ChangePasswordHandler {
    private final RefreshTokenService refreshTokenService;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public ChangePasswordHandler(
            RefreshTokenService refreshTokenService,
            AuditService auditService,
            NotificationService notificationService
    ) {
        this.refreshTokenService = refreshTokenService;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    public abstract void validate(UserAccount account);

    public void afterReset(User user) {
        UserAccount account = user.getAccount();

        refreshTokenService.revokeAllFor(user.getId());

        auditService.log(
                user.getId(),
                AuditAction.PASSWORD_CHANGED,
                UserAccount.class.getSimpleName(),
                account.getId(),
                null,
                null
        );

        notificationService.schedule(
                AuthEmailFactory.changePassword(
                        user.getId(),
                        account.getEmail(),
                        UUID.randomUUID().toString(),
                        account.getUpdatedAt()
                )
        );
    }
}
