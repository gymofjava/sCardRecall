package ir.hamedrostamkhani.backend.auth.exception;

/**
 * Thrown when a disabled account attempts to authenticate or access
 * a protected operation.
 */
public class AccountDisabledException extends RuntimeException {

    public AccountDisabledException() {
        super("The account is disabled.");
    }

    public AccountDisabledException(String message) {
        super(message);
    }
}