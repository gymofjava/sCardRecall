package ir.hamedrostamkhani.backend.auth.application;

public interface PasswordResetUrlBuilder {
    String buildPasswordResetUrl(String token);

    String buildSuperAdminRecoveryUrl(String token);
}
