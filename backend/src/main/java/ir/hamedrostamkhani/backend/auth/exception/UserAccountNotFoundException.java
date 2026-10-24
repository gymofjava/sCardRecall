package ir.hamedrostamkhani.backend.auth.exception;

/**
 * Thrown when an authentication account cannot be found.
 */
public class UserAccountNotFoundException extends RuntimeException {

    public UserAccountNotFoundException(Long userId) {
        super("User account not found for user: " + userId);
    }
}