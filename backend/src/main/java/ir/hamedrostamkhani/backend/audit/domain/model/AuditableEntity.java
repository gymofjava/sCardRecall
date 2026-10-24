package ir.hamedrostamkhani.backend.audit.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Base entity for persistent objects that require creation,
 * modification, and soft-deletion auditing.
 *
 * <p>Creation and modification metadata are populated automatically
 * through Spring Data JPA auditing. Soft-deletion metadata is managed
 * explicitly by the application's soft-delete abstraction.</p>
 */
@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class AuditableEntity {

    /**
     * Timestamp at which the entity was created.
     */
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * ID of the authenticated user who created the entity.
     */
    @CreatedBy
    @Column(updatable = false)
    private Long createdBy;

    /**
     * Timestamp of the last modification.
     */
    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /**
     * ID of the authenticated user who performed the last modification.
     */
    @LastModifiedBy
    private Long updatedBy;
}