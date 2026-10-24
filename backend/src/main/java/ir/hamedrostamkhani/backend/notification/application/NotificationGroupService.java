package ir.hamedrostamkhani.backend.notification.application;

import ir.hamedrostamkhani.backend.notification.domain.model.NotificationGroup;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationType;

public interface NotificationGroupService {

    NotificationGroup getOrCreate(
        NotificationType type,
        Long userId,
        String eventId
    );

    NotificationGroup getById(Long groupId);
}