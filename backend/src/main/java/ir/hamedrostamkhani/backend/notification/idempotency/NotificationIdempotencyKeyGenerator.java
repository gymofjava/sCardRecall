package ir.hamedrostamkhani.backend.notification.idempotency;

import ir.hamedrostamkhani.backend.notification.domain.model.NotificationChannel;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationType;

public interface NotificationIdempotencyKeyGenerator {

    String generate(
            NotificationType type,
            Long userId,
            String eventId,
            NotificationChannel channel
    );
}