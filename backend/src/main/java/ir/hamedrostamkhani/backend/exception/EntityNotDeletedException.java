package ir.hamedrostamkhani.backend.exception;

// todo: In GlobalExceptionHandler use Error code: 409 CONFLICT
public class EntityNotDeletedException extends RuntimeException {

    public EntityNotDeletedException() {
        super("Entity is not deleted");
    }

    public EntityNotDeletedException(String message) {
        super(message);
    }
}
