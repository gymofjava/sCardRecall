package ir.hamedrostamkhani.backend.notification.application;

import ir.hamedrostamkhani.backend.notification.domain.model.Notification;
import ir.hamedrostamkhani.backend.notification.idempotency.NotificationIdempotencyKeyGenerator;
import ir.hamedrostamkhani.backend.notification.domain.repository.NotificationRepository;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationStatus;
import ir.hamedrostamkhani.backend.notification.dto.NotificationCreatedEvent;
import ir.hamedrostamkhani.backend.notification.dto.NotificationRequest;
import ir.hamedrostamkhani.backend.notification.exception.NotificationNotFoundException;
import ir.hamedrostamkhani.backend.notification.preference.NotificationPreferenceProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DefaultNotificationService implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationPreferenceProvider preferenceProvider;
    private final NotificationIdempotencyKeyGenerator idempotencyKeyGenerator;
    private final NotificationGroupService notificationGroupService;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public Notification schedule(NotificationRequest request) {

        if (!preferenceProvider.isAllowed(
                request.userId(),
                request.type(),
                request.category(),
                request.channel()
        )) {
            return null;
        }

        String idempotencyKey =
                idempotencyKeyGenerator.generate(
                        request.type(),
                        request.userId(),
                        request.eventId(),
                        request.channel()
                );

        Optional<Notification> existing =
                notificationRepository.findByIdempotencyKey(
                        idempotencyKey
                );

        if (existing.isPresent()) {
            return existing.get();
        }

        Notification notification = new Notification();

        notification.setUserId(request.userId());
        notification.setType(request.type());
        notification.setCategory(request.category());
        notification.setChannel(request.channel());
        notification.setTemplateKey(request.templateKey());
        notification.setTemplateVersion(request.templateVersion());
        notification.setRecipient(request.recipient());
        notification.setTemplateVariables(
                request.templateVariables() == null
                        ? new HashMap<>()
                        : new HashMap<>(request.templateVariables())
        );
        notification.setIdempotencyKey(idempotencyKey);
        notification.setStatus(NotificationStatus.PENDING);
        notification.setAttemptCount(0);
        notification.setNextAttemptAt(LocalDateTime.now());

        notification.setNotificationGroup(
                notificationGroupService.getOrCreate(
                        request.type(),
                        request.userId(),
                        request.eventId()
                )
        );

        Notification saved =
                notificationRepository.save(notification);

        eventPublisher.publishEvent(
                new NotificationCreatedEvent(saved.getId())
        );

        return saved;
    }

    @Override
    public Notification getById(Long notificationId) {

        return notificationRepository
                .findById(notificationId)
                .orElseThrow(
                        () -> new NotificationNotFoundException(
                                notificationId
                        )
                );
    }
}