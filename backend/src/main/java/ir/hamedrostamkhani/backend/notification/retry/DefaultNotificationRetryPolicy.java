package ir.hamedrostamkhani.backend.notification.retry;

import ir.hamedrostamkhani.backend.notification.domain.model.Notification;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DefaultNotificationRetryPolicy implements NotificationRetryPolicy {

    // todo: get this from settings (search for 'NotificationSettingsProvider' and 'SettingNotificationSettingsProvider' in ChatGPT)
    private static final int MAX_ATTEMPTS = 4;

    @Override
    public boolean shouldRetry(Notification notification) {
        return notification.getAttemptCount() < MAX_ATTEMPTS;
    }

    @Override
    public LocalDateTime nextAttemptAt(Notification notification) {

        long delayMinutes =
                switch (notification.getAttemptCount()) {
                    case 1 -> 1;
                    case 2 -> 5;
                    case 3 -> 30;
                    default -> 60;
                };

        return LocalDateTime.now()
                .plusMinutes(delayMinutes);
    }

    @Override
    public String sanitizeError(String error) {

        if (error == null || error.isBlank()) {
            return "Unknown notification error";
        }

        String sanitized = error
                .replaceAll("[\\r\\n]+", " ")
                .trim();

        if (sanitized.length() > 2000) {
            sanitized = sanitized.substring(0, 2000);
        }

        return sanitized;
    }
}