package ir.hamedrostamkhani.backend.auth.exception;

/**
 * Thrown when a supplied password does not satisfy the required
 * authentication or password-change conditions.
 */
public class InvalidPasswordException extends RuntimeException {

    public InvalidPasswordException() {
        super("The provided password is invalid.");
    }

    public InvalidPasswordException(String message) {
        super(message);
    }
}