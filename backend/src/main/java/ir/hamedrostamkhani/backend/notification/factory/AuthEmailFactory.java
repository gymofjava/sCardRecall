package ir.hamedrostamkhani.backend.notification.factory;

import ir.hamedrostamkhani.backend.notification.domain.model.NotificationCategory;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationChannel;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationTemplateKey;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationType;
import ir.hamedrostamkhani.backend.notification.dto.NotificationRequest;
import ir.hamedrostamkhani.backend.utils.DateUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.thymeleaf.util.StringUtils.capitalize;

public final class AuthEmailFactory {
    private static final int TEMPLATE_VERSION = 1;

    private AuthEmailFactory() {}

    public static NotificationRequest registration(
            Long userId,
            String recipient,
            String eventId,
            String firstName,
            String lastName
    ) {
        return create(
                userId,
                recipient,
                eventId,
                NotificationType.REGISTRATION,
                NotificationTemplateKey.REGISTRATION,
                Map.of(
                        "userName", capitalize(firstName) + " " + capitalize(lastName)
                )
        );
    }

    public static NotificationRequest changePassword(
            Long userId,
            String recipient,
            String eventId,
            LocalDateTime changedAt
    ) {
        return create(
                userId,
                recipient,
                eventId,
                NotificationType.PASSWORD_CHANGE,
                NotificationTemplateKey.PASSWORD_CHANGE,
                Map.of(
                        "changedAt", DateUtils.formatDateTime(changedAt)
                )
        );
    }

    public static NotificationRequest forgotPassword(
            Long userId,
            String recipient,
            String eventId,
            String resetUrl,
            LocalDateTime expiresAt
    ) {
        return create(
                userId,
                recipient,
                eventId,
                NotificationType.FORGET_PASSWORD,
                NotificationTemplateKey.FORGET_PASSWORD,
                Map.of(
                        "resetUrl", resetUrl,
                        "expiresAt", DateUtils.formatDateTime(expiresAt)
                )
        );
    }

    public static NotificationRequest passwordReset(
            Long userId,
            String recipient,
            String eventId
    ) {
        return create(
                userId,
                recipient,
                eventId,
                NotificationType.PASSWORD_RESET,
                NotificationTemplateKey.PASSWORD_RESET,
                new HashMap<>()
        );
    }

    public static NotificationRequest lockAccount(
            Long userId,
            String recipient,
            String eventId,
            LocalDateTime lockedAt
    ) {
        return create(
                userId,
                recipient,
                eventId,
                NotificationType.ACCOUNT_LOCKED,
                NotificationTemplateKey.ACCOUNT_LOCKED,
                Map.of(
                        "lockedAt", DateUtils.formatDateTime(lockedAt)
                )
        );
    }

    private static NotificationRequest create(
            Long userId,
            String recipient,
            String eventId,
            NotificationType type,
            NotificationTemplateKey templateKey,
            Map<String,Object> templateVariables
    ) {
        return new NotificationRequest(
                userId,
                recipient,
                eventId,
                type,
                NotificationCategory.TRANSACTIONAL,
                NotificationChannel.EMAIL,
                templateKey,
                TEMPLATE_VERSION,
                templateVariables
        );
    }
}