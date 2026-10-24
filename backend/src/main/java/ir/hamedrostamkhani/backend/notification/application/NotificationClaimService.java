package ir.hamedrostamkhani.backend.notification.application;

import ir.hamedrostamkhani.backend.notification.domain.model.NotificationStatus;
import ir.hamedrostamkhani.backend.notification.domain.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NotificationClaimService {

    private final NotificationRepository notificationRepository;

    @Transactional
    public boolean claim(Long notificationId) {

        LocalDateTime now = LocalDateTime.now();

        return notificationRepository.claimForProcessing(
            notificationId,
            NotificationStatus.PENDING,
            NotificationStatus.PROCESSING,
            now
        ) == 1;
    }

    @Transactional
    public int requeueStale(LocalDateTime threshold) {

        LocalDateTime now = LocalDateTime.now();

        return notificationRepository.requeueStaleProcessing(
            NotificationStatus.PROCESSING,
            NotificationStatus.PENDING,
            threshold,
            now
        );
    }
}