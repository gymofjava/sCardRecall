package ir.hamedrostamkhani.backend.auth.exception;

/**
 * Thrown when a pending account attempts to perform an operation
 * that requires an active account.
 */
public class AccountPendingException extends RuntimeException {

    public AccountPendingException() {
        super("The account is pending activation.");
    }

    public AccountPendingException(String message) {
        super(message);
    }
}