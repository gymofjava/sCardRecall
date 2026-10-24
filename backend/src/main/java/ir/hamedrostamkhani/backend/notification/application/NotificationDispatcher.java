package ir.hamedrostamkhani.backend.notification.application;

public interface NotificationDispatcher {

    void dispatch(Long notificationId);
}