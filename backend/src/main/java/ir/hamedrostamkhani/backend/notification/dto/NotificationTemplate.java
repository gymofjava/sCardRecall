package ir.hamedrostamkhani.backend.notification.dto;

import ir.hamedrostamkhani.backend.notification.domain.model.NotificationChannel;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationTemplateKey;

public record NotificationTemplate(
        NotificationTemplateKey key,
        NotificationChannel channel,
        int version,
        String subjectTemplate,
        String htmlTemplate,
        String textTemplate
) {
}