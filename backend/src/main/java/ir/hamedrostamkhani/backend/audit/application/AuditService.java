package ir.hamedrostamkhani.backend.audit.application;

import ir.hamedrostamkhani.backend.audit.domain.model.AuditAction;

public interface AuditService {

    void log(
            Long userId,
            AuditAction action,
            String entityType,
            Long entityId,
            String ipAddress,
            String details
    );
}