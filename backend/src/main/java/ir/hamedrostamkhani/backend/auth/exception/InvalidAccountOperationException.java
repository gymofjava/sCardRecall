package ir.hamedrostamkhani.backend.auth.exception;

/**
 * Thrown when an account operation violates a domain-level business rule.
 */
public class InvalidAccountOperationException extends RuntimeException {

    public InvalidAccountOperationException(String message) {
        super(message);
    }
}