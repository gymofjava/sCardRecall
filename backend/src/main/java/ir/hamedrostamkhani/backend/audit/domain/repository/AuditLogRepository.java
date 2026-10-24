package ir.hamedrostamkhani.backend.audit.domain.repository;

import ir.hamedrostamkhani.backend.audit.domain.model.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository
        extends JpaRepository<AuditLog, Long> {

    Page<AuditLog> findAllByUserIdOrderByCreatedAtDesc(
            Long userId,
            Pageable pageable
    );

    Page<AuditLog> findAllByOrderByCreatedAtDesc(
            Pageable pageable
    );
}