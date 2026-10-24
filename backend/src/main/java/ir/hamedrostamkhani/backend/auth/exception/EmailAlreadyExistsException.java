package ir.hamedrostamkhani.backend.auth.exception;

/**
 * Thrown when an attempt is made to register an already-used email address.
 */
public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException(String email) {
        super("An account with email already exists: " + email);
    }
}