package ir.hamedrostamkhani.backend.notification.application;

import ir.hamedrostamkhani.backend.notification.domain.model.Notification;
import ir.hamedrostamkhani.backend.notification.dto.NotificationRequest;

public interface NotificationService {

    Notification schedule(NotificationRequest request);

    Notification getById(Long notificationId);
}