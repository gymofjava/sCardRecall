package ir.hamedrostamkhani.backend.auth.presentation.dto.response;

public record LoginResponse(
        String accessToken,
        String refreshToken,
        long accessTokenExpiresIn
) {
}