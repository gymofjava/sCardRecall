package ir.hamedrostamkhani.backend.notification.application;

import ir.hamedrostamkhani.backend.notification.dto.NotificationCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class NotificationEventListener {

    private final NotificationDispatcher notificationDispatcher;

    @Async("notificationTaskExecutor")
    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void handle(NotificationCreatedEvent event) {

        notificationDispatcher.dispatch(
                event.notificationId()
        );
    }
}