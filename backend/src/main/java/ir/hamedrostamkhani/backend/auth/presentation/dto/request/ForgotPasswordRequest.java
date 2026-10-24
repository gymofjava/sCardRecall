package ir.hamedrostamkhani.backend.auth.presentation.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload used to initiate the password-reset process.
 */
public record ForgotPasswordRequest(

        @NotBlank
        @Email
        @Size(max = 320)
        String email

) {
}