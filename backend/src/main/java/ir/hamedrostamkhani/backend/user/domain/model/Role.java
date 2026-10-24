package ir.hamedrostamkhani.backend.user.domain.model;

/**
 * Defines the administrative level of a system account.
 *
 * <p>The system has exactly one SUPER_ADMIN. Multiple ADMIN accounts
 * may exist, while USER accounts represent regular application users.</p>
 */
public enum Role {

    /**
     * Regular application user.
     */
    USER,

    /**
     * Administrator responsible for managing regular users.
     */
    ADMIN,

    /**
     * The single system-wide administrator with full administrative access.
     */
    SUPER_ADMIN
}