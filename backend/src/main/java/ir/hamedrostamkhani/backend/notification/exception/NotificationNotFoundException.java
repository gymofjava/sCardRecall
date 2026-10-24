package ir.hamedrostamkhani.backend.notification.exception;

public class NotificationNotFoundException
        extends NotificationException {

    public NotificationNotFoundException(Long notificationId) {
        super("Notification not found: " + notificationId);
    }
}