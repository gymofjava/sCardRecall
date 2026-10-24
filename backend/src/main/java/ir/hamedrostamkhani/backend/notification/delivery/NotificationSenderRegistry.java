package ir.hamedrostamkhani.backend.notification.delivery;

import ir.hamedrostamkhani.backend.notification.domain.model.NotificationChannel;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class NotificationSenderRegistry {

    private final Map<NotificationChannel, NotificationSender> senders;

    public NotificationSenderRegistry(List<NotificationSender> notificationSenders) {

        this.senders = new EnumMap<>(NotificationChannel.class);

        for (NotificationSender sender : notificationSenders) {

            NotificationChannel channel =
                    sender.channel();

            NotificationSender previous =
                    senders.put(channel, sender);

            if (previous != null) {

                throw new IllegalStateException(
                        "Multiple notification senders registered " +
                                "for channel: " + channel
                );
            }
        }
    }

    public NotificationSender get(NotificationChannel channel) {

        NotificationSender sender =
                senders.get(channel);

        if (sender == null) {

            throw new IllegalStateException(
                    "No notification sender for channel: "
                            + channel
            );
        }

        return sender;
    }
}