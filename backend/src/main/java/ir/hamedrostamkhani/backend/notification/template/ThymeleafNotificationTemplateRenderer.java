package ir.hamedrostamkhani.backend.notification.template;

import ir.hamedrostamkhani.backend.notification.dto.NotificationTemplate;
import ir.hamedrostamkhani.backend.notification.dto.RenderedNotificationTemplate;
import ir.hamedrostamkhani.backend.notification.exception.NotificationTemplateException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class ThymeleafNotificationTemplateRenderer
        implements NotificationTemplateRenderer {

    private final TemplateEngine templateEngine;

    @Override
    public RenderedNotificationTemplate render(
            NotificationTemplate template,
            Map<String, Object> variables
    ) {
        try {
            Context context = new Context();

            if (variables != null) {
                context.setVariables(variables);
            }

//            String subject =
//                    templateEngine.process(
//                            template.subjectTemplate(),
//                            context
//                    );

            String subject = template.subjectTemplate();

            String htmlBody =
                    templateEngine.process(
                            template.htmlTemplate(),
                            context
                    );

            String textBody =
                    templateEngine.process(
                            template.textTemplate(),
                            context
                    );

            return new RenderedNotificationTemplate(
                    subject,
                    htmlBody,
                    textBody
            );

        } catch (Exception exception) {
            throw new NotificationTemplateException(
                    "Failed to render notification template: "
                            + template.key(),
                    exception
            );
        }
    }
}