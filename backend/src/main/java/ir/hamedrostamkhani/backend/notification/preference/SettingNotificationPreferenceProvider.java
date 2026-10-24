package ir.hamedrostamkhani.backend.notification.preference;

import ir.hamedrostamkhani.backend.notification.domain.model.NotificationCategory;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationChannel;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationType;
import org.springframework.stereotype.Component;

@Component
public class SettingNotificationPreferenceProvider
        implements NotificationPreferenceProvider {

    @Override
    public boolean isAllowed(
            Long userId,
            NotificationType type,
            NotificationCategory category,
            NotificationChannel channel
    ) {
        /*
         * Intentionally returns true for now.
         *
         * This class is the integration point for the future
         * SettingService / SettingDefinition / SettingValue system.
         *
         * When the settings module is implemented, this implementation
         * should read the corresponding notification preference from
         * SettingService instead of accessing SettingRepository directly.
         */
        return true;
    }
}