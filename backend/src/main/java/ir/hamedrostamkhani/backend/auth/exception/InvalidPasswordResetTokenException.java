package ir.hamedrostamkhani.backend.auth.exception;

/**
 * Thrown when a password-reset token is invalid, expired, or unusable.
 */
public class InvalidPasswordResetTokenException extends RuntimeException {

    public InvalidPasswordResetTokenException() {
        super("The password reset token is invalid or expired.");
    }

    public InvalidPasswordResetTokenException(String message) {
        super(message);
    }
}