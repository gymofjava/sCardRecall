package ir.hamedrostamkhani.backend.auth.exception;

/**
 * Thrown when a locked account attempts to authenticate.
 */
public class AccountLockedException extends RuntimeException {

    public AccountLockedException() {
        super("The account is locked.");
    }

    public AccountLockedException(String message) {
        super(message);
    }
}