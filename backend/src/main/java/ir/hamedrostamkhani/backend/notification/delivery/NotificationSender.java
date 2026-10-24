package ir.hamedrostamkhani.backend.notification.delivery;


import ir.hamedrostamkhani.backend.notification.domain.model.Notification;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationChannel;

public interface NotificationSender {

    NotificationChannel channel();

    void send(Notification notification);
}