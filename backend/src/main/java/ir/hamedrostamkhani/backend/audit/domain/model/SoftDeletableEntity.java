package ir.hamedrostamkhani.backend.audit.domain.model;

import ir.hamedrostamkhani.backend.audit.application.SoftDeletable;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@MappedSuperclass
public abstract class SoftDeletableEntity extends AuditableEntity implements SoftDeletable {


    /**
     * Timestamp at which the entity was soft-deleted.
     *
     * <p>A {@code null} value means the entity is not soft-deleted.</p>
     */
    @Column
    private LocalDateTime deletedAt;

    /**
     * ID of the authenticated user who performed the soft deletion.
     */
    @Column
    private Long deletedBy;
}