package ir.hamedrostamkhani.backend.notification.idempotency;

import ir.hamedrostamkhani.backend.notification.domain.model.NotificationType;
import org.springframework.stereotype.Component;

@Component
public class DefaultNotificationGroupKeyGenerator
        implements NotificationGroupKeyGenerator {

    @Override
    public String generate(
            NotificationType type,
            Long userId,
            String eventId
    ) {

        if (type == null) {
            throw new IllegalArgumentException(
                    "Notification type is required"
            );
        }

        if (userId == null) {
            throw new IllegalArgumentException(
                    "User ID is required"
            );
        }

        if (eventId == null || eventId.isBlank()) {
            throw new IllegalArgumentException(
                    "event ID is required"
            );
        }

        return String.format(
                "%s:%d:%s",
                type.name().toLowerCase(),
                userId,
                eventId
        );
    }
}