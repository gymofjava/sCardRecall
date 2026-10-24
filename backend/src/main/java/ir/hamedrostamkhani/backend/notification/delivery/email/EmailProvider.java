package ir.hamedrostamkhani.backend.notification.delivery.email;

public interface EmailProvider {

    void send(
            String recipient,
            String subject,
            String htmlBody,
            String textBody
    );
}