package ir.hamedrostamkhani.backend.notification.schedule;

import ir.hamedrostamkhani.backend.notification.domain.model.NotificationStatus;
import ir.hamedrostamkhani.backend.notification.preference.NotificationSettingsProvider;
import ir.hamedrostamkhani.backend.notification.domain.repository.NotificationRepository;
import ir.hamedrostamkhani.backend.notification.application.NotificationClaimService;
import ir.hamedrostamkhani.backend.notification.application.NotificationDispatcher;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class NotificationRetryScheduler {

    private final NotificationRepository notificationRepository;
    private final NotificationClaimService claimService;
    private final NotificationDispatcher dispatcher;
    private final NotificationSettingsProvider settingsProvider;

    // todo: you can get this value from settingDefinition too
    @Value("${app.notification.retry.processing-timeout:PT10M}")
    private Duration processingTimeout;

    @Scheduled(
            fixedDelayString =
                    "${app.notification.retry.fixed-delay:60000}"
    )
    public void processNotifications() {

        recoverStaleNotifications();
        processPendingNotifications();
    }

    private void recoverStaleNotifications() {

        LocalDateTime threshold =
                LocalDateTime.now()
                        .minus(processingTimeout);

        claimService.requeueStale(threshold);
    }

    private void processPendingNotifications() {

        LocalDateTime now = LocalDateTime.now();

        int batchSize =
                settingsProvider.getBatchSize();

        Pageable pageable =
                PageRequest.of(
                        0,
                        batchSize
                );

        notificationRepository
                .findByStatusAndNextAttemptAtLessThanEqualOrderByCreatedAtAsc(
                        NotificationStatus.PENDING,
                        now,
                        pageable
                ).forEach(notification ->
                        dispatcher.dispatch(notification.getId())
                );
    }
}