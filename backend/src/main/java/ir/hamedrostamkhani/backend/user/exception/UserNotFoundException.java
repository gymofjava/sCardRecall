package ir.hamedrostamkhani.backend.user.exception;

/**
 * Thrown when a requested user does not exist or is not accessible
 * through the requested operation.
 */
public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(Long userId) {
        super("User not found: " + userId);
    }
}