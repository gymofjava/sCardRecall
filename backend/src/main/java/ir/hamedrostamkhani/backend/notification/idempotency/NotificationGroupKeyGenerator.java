package ir.hamedrostamkhani.backend.notification.idempotency;

import ir.hamedrostamkhani.backend.notification.domain.model.NotificationType;

public interface NotificationGroupKeyGenerator {

    String generate(
            NotificationType type,
            Long userId,
            String eventId
    );
}