package ir.hamedrostamkhani.backend.auth.presentation.dto.response;

/**
 * Authentication response returned after successful login.
 */
public record AuthResponse(

        String accessToken,

        String refreshToken

) {
}