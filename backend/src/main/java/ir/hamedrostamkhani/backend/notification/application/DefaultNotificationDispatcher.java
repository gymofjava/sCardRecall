package ir.hamedrostamkhani.backend.notification.application;

import ir.hamedrostamkhani.backend.notification.domain.model.Notification;
import ir.hamedrostamkhani.backend.notification.domain.repository.NotificationRepository;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationStatus;
import ir.hamedrostamkhani.backend.notification.delivery.NotificationSender;
import ir.hamedrostamkhani.backend.notification.delivery.NotificationSenderRegistry;
import ir.hamedrostamkhani.backend.notification.retry.NotificationRetryPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DefaultNotificationDispatcher implements NotificationDispatcher {

    private final NotificationRepository notificationRepository;
    private final NotificationRetryPolicy retryPolicy;
    private final NotificationClaimService claimService;
    private final NotificationSenderRegistry notificationSenderRegistry;

    @Override
    @Transactional
    public void dispatch(Long notificationId) {

        if (!claimService.claim(notificationId)) {
            return;
        }

        Notification notification =
                notificationRepository.findById(notificationId)
                        .orElse(null);

        if (notification == null) {
            return;
        }

        try {

            NotificationSender sender =
                    notificationSenderRegistry.get(
                            notification.getChannel()
                    );

            sender.send(notification);

            markAsSent(notification);

        } catch (Exception exception) {

            markAsFailed(notification, exception);
        }
    }

    @Transactional
    protected void markAsSent(Notification notification) {

        notification.setStatus(NotificationStatus.SENT);
        notification.setSentAt(LocalDateTime.now());
        notification.setProcessingStartedAt(null);
        notification.setNextAttemptAt(null);
        notification.setFailedAt(null);
        notification.setLastError(null);

        notificationRepository.save(notification);
    }

    @Transactional
    protected void markAsFailed(Notification notification, Exception exception) {

        notification.setLastError(
                retryPolicy.sanitizeError(
                        exception.getMessage()
                )
        );

        notification.setFailedAt(LocalDateTime.now());
        notification.setProcessingStartedAt(null);

        if (retryPolicy.shouldRetry(notification)) {

            notification.setStatus(NotificationStatus.PENDING);
            notification.setNextAttemptAt(
                    retryPolicy.nextAttemptAt(notification)
            );

        } else {

            notification.setStatus(NotificationStatus.FAILED);
            notification.setNextAttemptAt(null);
        }

        notificationRepository.save(notification);
    }
}