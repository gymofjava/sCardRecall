package ir.hamedrostamkhani.backend.notification.application;

import ir.hamedrostamkhani.backend.notification.domain.model.NotificationGroup;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationType;
import ir.hamedrostamkhani.backend.notification.idempotency.NotificationGroupKeyGenerator;
import ir.hamedrostamkhani.backend.notification.domain.repository.NotificationGroupRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DefaultNotificationGroupService implements NotificationGroupService {

    private final NotificationGroupRepository repository;
    private final NotificationGroupKeyGenerator keyGenerator;

    @Override
    @Transactional
    public NotificationGroup getOrCreate(
            NotificationType type,
            Long userId,
            String eventId
    ) {

        String groupKey = keyGenerator.generate(
                type,
                userId,
                eventId
        );

        return repository.findByGroupKey(groupKey)
                .orElseGet(() -> create(
                        type,
                        userId,
                        groupKey
                ));
    }

    private NotificationGroup create(
            NotificationType type,
            Long userId,
            String groupKey
    ) {

        NotificationGroup group =
                new NotificationGroup();

        group.setUserId(userId);
        group.setType(type);
        group.setGroupKey(groupKey);

        return repository.save(group);
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationGroup getById(Long groupId) {

        return repository.findById(groupId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Notification group not found: " + groupId
                        )
                );
    }
}