package ir.hamedrostamkhani.backend.notification.preference;

import ir.hamedrostamkhani.backend.notification.domain.model.NotificationCategory;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationChannel;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationType;

public interface NotificationPreferenceProvider {

    boolean isAllowed(
            Long userId,
            NotificationType type,
            NotificationCategory category,
            NotificationChannel channel
    );
}