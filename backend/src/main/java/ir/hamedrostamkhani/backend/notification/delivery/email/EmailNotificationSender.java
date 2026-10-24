package ir.hamedrostamkhani.backend.notification.delivery.email;

import ir.hamedrostamkhani.backend.notification.delivery.NotificationSender;
import ir.hamedrostamkhani.backend.notification.domain.model.Notification;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationChannel;
import ir.hamedrostamkhani.backend.notification.dto.NotificationTemplate;
import ir.hamedrostamkhani.backend.notification.dto.RenderedNotificationTemplate;
import ir.hamedrostamkhani.backend.notification.template.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmailNotificationSender implements NotificationSender {

    private final EmailProvider emailProvider;
    private final NotificationTemplateResolver templateResolver;
    private final NotificationTemplateRenderer templateRenderer;

    @Override
    public NotificationChannel channel() {
        return NotificationChannel.EMAIL;
    }

    @Override
    public void send(Notification notification) {

        NotificationTemplate template =
                templateResolver.resolve(
                        notification.getTemplateKey(),
                        notification.getChannel(),
                        notification.getTemplateVersion()
                );

        RenderedNotificationTemplate rendered =
                templateRenderer.render(
                        template,
                        notification.getTemplateVariables()
                );

        emailProvider.send(
                notification.getRecipient(),
                rendered.subject(),
                rendered.htmlBody(),
                rendered.textBody()
        );
    }
}