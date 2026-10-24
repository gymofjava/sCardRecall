package ir.hamedrostamkhani.backend.auth.application;

public interface CurrentUserProvider {

    Long getCurrentUserId();

    String getCurrentUserEmail();

    boolean isAuthenticated();
}