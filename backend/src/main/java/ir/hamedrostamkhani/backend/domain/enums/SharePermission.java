package ir.hamedrostamkhani.backend.domain.enums;

public enum SharePermission {
    READ(1),
    WRITE(2),
    DELETE(3);

    private final int level;

    SharePermission(int level) {
        this.level = level;
    }

    /*
    For authorizing the user's access to Item(s)
     */
    public boolean includes(SharePermission required) {
        return this.level >= required.level;
    }
}