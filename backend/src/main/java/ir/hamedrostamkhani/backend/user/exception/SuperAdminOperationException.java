package ir.hamedrostamkhani.backend.user.exception;

/**
 * Thrown when an operation would violate the system's single
 * SUPER_ADMIN invariant.
 */
public class SuperAdminOperationException extends RuntimeException {

    public SuperAdminOperationException(String message) {
        super(message);
    }
}