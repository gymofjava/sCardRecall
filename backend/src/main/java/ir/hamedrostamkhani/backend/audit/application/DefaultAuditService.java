package ir.hamedrostamkhani.backend.audit.application;

import ir.hamedrostamkhani.backend.audit.domain.model.AuditLog;
import ir.hamedrostamkhani.backend.audit.domain.model.AuditAction;
import ir.hamedrostamkhani.backend.audit.domain.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DefaultAuditService implements AuditService {

    private final AuditLogRepository auditLogRepository;

    @Override
    @Transactional
    public void log(
            Long userId,
            AuditAction action,
            String entityType,
            Long entityId,
            String ipAddress,
            String details
    ) {

        AuditLog log = AuditLog.builder()
                .userId(userId)
                .action(action.name())
                .entityType(entityType)
                .entityId(entityId)
                .ipAddress(ipAddress)
                .details(details)
                .createdAt(LocalDateTime.now())
                .build();

        auditLogRepository.save(log);
    }
}