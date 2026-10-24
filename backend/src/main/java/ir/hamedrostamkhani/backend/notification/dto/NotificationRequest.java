package ir.hamedrostamkhani.backend.notification.dto;

import ir.hamedrostamkhani.backend.notification.domain.model.NotificationCategory;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationChannel;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationTemplateKey;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationType;

import java.util.Map;

public record NotificationRequest(
        Long userId,
        String recipient,
        String eventId,
        NotificationType type,
        NotificationCategory category,
        NotificationChannel channel,
        NotificationTemplateKey templateKey,
        Integer templateVersion,
        Map<String,Object> templateVariables
) {
}