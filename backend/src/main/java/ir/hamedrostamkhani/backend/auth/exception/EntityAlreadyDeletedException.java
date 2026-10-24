package ir.hamedrostamkhani.backend.auth.exception;


// todo: In GlobalExceptionHandler use Error code: 409 CONFLICT
public class EntityAlreadyDeletedException extends RuntimeException {
    public EntityAlreadyDeletedException() {
        super("Entity is already deleted");
    }

    public EntityAlreadyDeletedException(String message) {
        super(message);
    }
}
