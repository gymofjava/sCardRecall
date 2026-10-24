package ir.hamedrostamkhani.backend.audit.application;

import ir.hamedrostamkhani.backend.auth.exception.EntityAlreadyDeletedException;
import ir.hamedrostamkhani.backend.exception.EntityNotDeletedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Default implementation of {@link SoftDeleteService}.
 *
 * <p>This component is responsible only for managing the persistence state
 * associated with soft deletion. Authorization, ownership, role checks,
 * and other domain-specific business rules must be handled by the
 * calling domain service.</p>
 */
@Service
@Transactional
public class DefaultSoftDeleteService implements SoftDeleteService {

    /**
     * Marks the entity as soft-deleted.
     *
     * <p>The current timestamp and the ID of the user performing the
     * operation are stored as deletion metadata.</p>
     *
     * @param entity entity to soft-delete
     * @param deletedBy ID of the authenticated user performing the deletion
     * @throws EntityAlreadyDeletedException if the entity is already deleted
     */
    @Override
    public void delete(SoftDeletable entity, Long deletedBy) {
        if (isDeleted(entity)) {
            throw new EntityAlreadyDeletedException();
        }

        entity.setDeletedAt(LocalDateTime.now());
        entity.setDeletedBy(deletedBy);
    }

    /**
     * Restores a previously soft-deleted entity.
     *
     * <p>Restoration removes the deletion timestamp and the ID of the user
     * who performed the deletion. Other entity state, such as account
     * status, is intentionally left unchanged.</p>
     *
     * @param entity entity to restore
     * @throws EntityNotDeletedException if the entity is not currently deleted
     */
    @Override
    public void restore(SoftDeletable entity) {
        if (!isDeleted(entity)) {
            throw new EntityNotDeletedException();
        }

        entity.setDeletedAt(null);
        entity.setDeletedBy(null);
    }

    /**
     * Determines whether the entity is currently soft-deleted.
     *
     * <p>An entity is considered deleted when its deletion timestamp
     * is present.</p>
     *
     * @param entity entity to check
     * @return {@code true} if the entity is soft-deleted; otherwise {@code false}
     */
    @Override
    public boolean isDeleted(SoftDeletable entity) {
        return entity.getDeletedAt() != null;
    }
}
