package ir.hamedrostamkhani.backend.notification.template;

import ir.hamedrostamkhani.backend.notification.domain.model.NotificationChannel;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationTemplateKey;
import ir.hamedrostamkhani.backend.notification.dto.NotificationTemplate;

public interface NotificationTemplateResolver {

    NotificationTemplate resolve(
            NotificationTemplateKey key,
            NotificationChannel channel,
            int version
    );
}