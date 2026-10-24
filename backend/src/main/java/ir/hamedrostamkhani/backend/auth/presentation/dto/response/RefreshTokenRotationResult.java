package ir.hamedrostamkhani.backend.auth.presentation.dto.response;

import ir.hamedrostamkhani.backend.user.domain.model.User;

public record RefreshTokenRotationResult(
        User user,
        String refreshToken
) {
}