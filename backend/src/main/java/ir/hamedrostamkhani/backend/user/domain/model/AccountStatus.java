package ir.hamedrostamkhani.backend.user.domain.model;

/**
 * Represents the current operational state of a user account.
 *
 * <p>The deleted state is intentionally not part of this enum.
 * Soft deletion is represented independently through {@code deletedAt}
 * and {@code deletedBy} inherited from {@code AuditableEntity}.</p>
 */
public enum AccountStatus {

    /**
     * The account has been registered but has not yet been activated.
     */
    PENDING,

    /**
     * The account is active and allowed to authenticate.
     */
    ACTIVE,

    /**
     * The account has been manually disabled by an authorized administrator.
     */
    DISABLED,

    /**
     * The account has been temporarily locked because of security rules,
     * such as repeated failed authentication attempts.
     */
    LOCKED
}