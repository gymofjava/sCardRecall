package ir.hamedrostamkhani.backend.auth.presentation.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload used to change the currently authenticated user's password.
 */
public record ChangePasswordRequest(

        @NotBlank
        @Size(max = 128)
        String currentPassword,

        @NotBlank
        @Size(min = 8, max = 128)
        String newPassword

        // confirm password should be existed here and validated
) {
}