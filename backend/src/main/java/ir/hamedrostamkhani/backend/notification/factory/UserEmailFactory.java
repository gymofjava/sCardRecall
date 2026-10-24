package ir.hamedrostamkhani.backend.notification.factory;

import ir.hamedrostamkhani.backend.notification.domain.model.NotificationCategory;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationChannel;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationTemplateKey;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationType;
import ir.hamedrostamkhani.backend.notification.dto.NotificationRequest;

import java.util.HashMap;
import java.util.Map;

import static org.thymeleaf.util.StringUtils.capitalize;

public final class UserEmailFactory {

    private static final int TEMPLATE_VERSION = 1;

    private UserEmailFactory() {}

    public static NotificationRequest createUser(
            Long userId,
            String recipient,
            String eventId,
            String firstName,
            String lastName,
            String rawPassword
    ) {
        return create(
                userId,
                recipient,
                eventId,
                NotificationType.ADD_NEW_USER,
                NotificationTemplateKey.ADD_NEW_USER,
                Map.of(
                        "userName", capitalize(firstName) + " " + capitalize(lastName),
                        "temporaryPassword", rawPassword
                )
        );
    }

    public static NotificationRequest createAdmin(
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
                NotificationType.ADD_NEW_ADMIN,
                NotificationTemplateKey.ADD_NEW_ADMIN,
                Map.of(
                        "userName", capitalize(firstName) + " " + capitalize(lastName)
                )
        );
    }


    public static NotificationRequest approveUser(
            Long userId,
            String recipient,
            String eventId
    ) {
        return create(
                userId,
                recipient,
                eventId,
                NotificationType.USER_APPROVAL,
                NotificationTemplateKey.USER_APPROVAL,
                new HashMap<>()
        );
    }

    public static NotificationRequest disableAccount(
            Long userId,
            String recipient,
            String eventId
    ) {
        return create(
                userId,
                recipient,
                eventId,
                NotificationType.ACCOUNT_DISABLED,
                NotificationTemplateKey.ACCOUNT_DISABLED,
                new HashMap<>()
        );
    }

    public static NotificationRequest enableAccount(
            Long userId,
            String recipient,
            String eventId
    ) {
        return create(
                userId,
                recipient,
                eventId,
                NotificationType.ACCOUNT_ENABLED,
                NotificationTemplateKey.ACCOUNT_ENABLED,
                new HashMap<>()
        );
    }

    public static NotificationRequest promoteUser(
            Long userId,
            String recipient,
            String eventId
    ) {
        return create(
                userId,
                recipient,
                eventId,
                NotificationType.USER_PROMOTION,
                NotificationTemplateKey.USER_PROMOTION,
                new HashMap<>()
        );
    }

    public static NotificationRequest demoteAdmin(
            Long userId,
            String recipient,
            String eventId
    ) {
        return create(
                userId,
                recipient,
                eventId,
                NotificationType.ADMIN_DEMOTION,
                NotificationTemplateKey.ADMIN_DEMOTION,
                new HashMap<>()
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