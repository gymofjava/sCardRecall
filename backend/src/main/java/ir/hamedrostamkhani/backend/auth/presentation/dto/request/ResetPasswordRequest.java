package ir.hamedrostamkhani.backend.auth.presentation.dto.request;

import ir.hamedrostamkhani.backend.auth.validation.PasswordsMatch;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload used to reset a password using a valid reset token.
 */

@PasswordsMatch(
        password = "newPassword",
        confirmPassword = "confirmPassword"
)
public record ResetPasswordRequest(

        @NotBlank
        String token,

        @NotBlank
        @Size(min = 8, max = 128)
        String newPassword,

        @NotBlank
        String confirmPassword
) {
}