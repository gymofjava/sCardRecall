package ir.hamedrostamkhani.backend.notification.idempotency;

import ir.hamedrostamkhani.backend.notification.domain.model.NotificationChannel;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationType;
import org.springframework.stereotype.Component;

@Component
public class DefaultNotificationIdempotencyKeyGenerator 
        implements NotificationIdempotencyKeyGenerator {

    @Override
    public String generate(
            NotificationType type,
            Long userId,
            String eventId,
            NotificationChannel channel
    ) {
        if (type == null) {
            throw new IllegalArgumentException("Notification type is required");
        }

        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (eventId == null || eventId.isBlank()) {
            throw new IllegalArgumentException("Event ID is required");
        }

        if (channel == null) {
            throw new IllegalArgumentException("Notification channel is required");
        }

        return String.format(
                "%s:%d:%s:%s",
                type.name().toLowerCase(),
                userId,
                eventId,
                channel.name().toLowerCase()
        );
    }
}