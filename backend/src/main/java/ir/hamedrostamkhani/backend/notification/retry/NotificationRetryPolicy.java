package ir.hamedrostamkhani.backend.notification.retry;

import ir.hamedrostamkhani.backend.notification.domain.model.Notification;

import java.time.LocalDateTime;

public interface NotificationRetryPolicy {

    boolean shouldRetry(Notification notification);

    LocalDateTime nextAttemptAt(Notification notification);

    String sanitizeError(String error);
}