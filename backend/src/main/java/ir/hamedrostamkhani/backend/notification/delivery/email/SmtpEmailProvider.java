package ir.hamedrostamkhani.backend.notification.delivery.email;

import ir.hamedrostamkhani.backend.notification.config.NotificationProperties;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.io.UnsupportedEncodingException;


@Component
@RequiredArgsConstructor
public class SmtpEmailProvider implements EmailProvider {

    private final JavaMailSender mailSender;
    private final NotificationProperties properties;

    @Override
    public void send(
            String recipient,
            String subject,
            String htmlBody,
            String textBody
    ) {
        try {
            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(
                            message,
                            true,
                            "UTF-8"
                    );

            helper.setFrom(
                    properties.getFromEmail(),
                    properties.getFromName()
            );

            helper.setTo(recipient);
            helper.setSubject(subject);

            helper.setText(
                    textBody,
                    htmlBody
            );

            mailSender.send(message);

        } catch (MessagingException e) {
            throw new IllegalStateException(
                    "Failed to send email",
                    e
            );
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e); // todo
        }
    }
}