package ir.hamedrostamkhani.backend.audit.application;

import java.time.LocalDateTime;

/**
 * Defines the contract for entities that support soft deletion.
 *
 * <p>A soft-deletable entity remains physically stored in the database
 * while being marked as deleted through {@code deletedAt} and
 * {@code deletedBy}.</p>
 */
public interface SoftDeletable {

    /**
     * Returns the timestamp at which the entity was soft-deleted.
     *
     * @return deletion timestamp, or {@code null} when the entity is not deleted
     */
    LocalDateTime getDeletedAt();

    /**
     * Sets the timestamp at which the entity was soft-deleted.
     *
     * @param deletedAt deletion timestamp
     */
    void setDeletedAt(LocalDateTime deletedAt);

    /**
     * Returns the ID of the user who soft-deleted the entity.
     *
     * @return deleting user's ID, or {@code null} when the entity is not deleted
     */
    Long getDeletedBy();

    /**
     * Sets the ID of the user who soft-deleted the entity.
     *
     * @param deletedBy deleting user's ID
     */
    void setDeletedBy(Long deletedBy);
}