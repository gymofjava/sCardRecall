package ir.hamedrostamkhani.backend.audit.application;


import ir.hamedrostamkhani.backend.auth.exception.EntityAlreadyDeletedException;
import ir.hamedrostamkhani.backend.exception.EntityNotDeletedException;

/**
 * Provides reusable soft-deletion operations for entities implementing
 * {@link SoftDeletable}.
 *
 * <p>This abstraction centralizes the state changes required for soft
 * deletion and restoration. Entity-specific authorization, ownership,
 * role checks, and other business rules remain the responsibility of
 * the calling domain service.</p>
 */
public interface SoftDeleteService {

    /**
     * Marks the given entity as soft-deleted.
     *
     * <p>The entity's deletion timestamp and the ID of the user who
     * performed the deletion are recorded. This operation does not
     * perform authorization or business-rule checks.</p>
     *
     * @param entity entity to soft-delete
     * @param deletedBy ID of the authenticated user performing the deletion
     * @throws EntityAlreadyDeletedException if the entity has already
     *         been soft-deleted
     */
    void delete(SoftDeletable entity, Long deletedBy);

    /**
     * Restores a previously soft-deleted entity.
     *
     * <p>Restoration clears the deletion metadata. This operation does not
     * perform authorization or business-rule checks and does not modify
     * any other entity state such as account status.</p>
     *
     * @param entity entity to restore
     * @throws EntityNotDeletedException if the entity has not been
     *         soft-deleted
     */
    void restore(SoftDeletable entity);

    /**
     * Determines whether the given entity has been soft-deleted.
     *
     * @param entity entity to check
     * @return {@code true} if the entity is soft-deleted; otherwise {@code false}
     */
    boolean isDeleted(SoftDeletable entity);
}
