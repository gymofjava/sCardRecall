package ir.hamedrostamkhani.backend.notification.template;

import ir.hamedrostamkhani.backend.notification.dto.NotificationTemplate;
import ir.hamedrostamkhani.backend.notification.dto.RenderedNotificationTemplate;

import java.util.Map;

public interface NotificationTemplateRenderer {

    RenderedNotificationTemplate render(
            NotificationTemplate template,
            Map<String, Object> variables
    );
}