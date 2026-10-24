package ir.hamedrostamkhani.backend.notification.domain.repository;

import ir.hamedrostamkhani.backend.notification.domain.model.Notification;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Optional<Notification> findByIdempotencyKey(
            String idempotencyKey
    );

    List<Notification> findByStatusAndNextAttemptAtLessThanEqualOrderByCreatedAtAsc(
            NotificationStatus status,
            LocalDateTime now,
            Pageable pageable
    );

    @Modifying
    @Query("""
        UPDATE Notification n
           SET n.status = :processingStatus,
               n.processingStartedAt = :now,
               n.attemptCount = n.attemptCount + 1
         WHERE n.id = :notificationId
           AND n.status = :pendingStatus
           AND n.nextAttemptAt <= :now
    """)
    int claimForProcessing(
            @Param("notificationId")
            Long notificationId,

            @Param("pendingStatus")
            NotificationStatus pendingStatus,

            @Param("processingStatus")
            NotificationStatus processingStatus,

            @Param("now")
            LocalDateTime now
    );

    @Modifying
    @Query("""
        UPDATE Notification n
           SET n.status = :pendingStatus,
               n.processingStartedAt = null,
               n.nextAttemptAt = :now
         WHERE n.status = :processingStatus
           AND n.processingStartedAt <= :threshold
    """)
    int requeueStaleProcessing(
            @Param("processingStatus")
            NotificationStatus processingStatus,

            @Param("pendingStatus")
            NotificationStatus pendingStatus,

            @Param("threshold")
            LocalDateTime threshold,

            @Param("now")
            LocalDateTime now
    );
}