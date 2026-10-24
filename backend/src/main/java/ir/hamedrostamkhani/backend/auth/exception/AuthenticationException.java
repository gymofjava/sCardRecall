package ir.hamedrostamkhani.backend.auth.exception;

/**
 * Represents an authentication failure that should not expose
 * sensitive account information to the client.
 */
public class AuthenticationException extends RuntimeException {

    public AuthenticationException() {
        super("Invalid email or password.");
    }

    public AuthenticationException(String message) {
        super(message);
    }
}