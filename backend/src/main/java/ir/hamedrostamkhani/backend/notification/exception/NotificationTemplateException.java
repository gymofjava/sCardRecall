package ir.hamedrostamkhani.backend.notification.exception;

public class NotificationTemplateException
        extends NotificationException {

    public NotificationTemplateException(String message) {
        super(message);
    }

    public NotificationTemplateException(
            String message,
            Throwable cause
    ) {
        super(message, cause);
    }
}