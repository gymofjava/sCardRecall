package ir.hamedrostamkhani.backend.notification.dto;

public record RenderedNotificationTemplate(

        String subject,

        String htmlBody,

        String textBody
) {
}