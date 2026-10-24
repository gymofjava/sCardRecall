package ir.hamedrostamkhani.backend.auth.presentation.dto.response;

import java.time.LocalDateTime;

public record PasswordResetDTO(
        String rawToken,
        Long id,
        LocalDateTime expiresAt
) {
}
