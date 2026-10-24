package ir.hamedrostamkhani.backend.notification.domain.repository;

import ir.hamedrostamkhani.backend.notification.domain.model.NotificationGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotificationGroupRepository extends JpaRepository<NotificationGroup, Long> {

    Optional<NotificationGroup> findByGroupKey(
        String groupKey
    );

    boolean existsByGroupKey(
        String groupKey
    );
}