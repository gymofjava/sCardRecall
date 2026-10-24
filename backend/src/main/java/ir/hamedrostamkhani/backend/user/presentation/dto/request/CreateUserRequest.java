package ir.hamedrostamkhani.backend.user.presentation.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload used by an administrator to create a regular user.
 */
public record CreateUserRequest(

        @NotBlank
        @Size(max = 100)
        String firstName,

        @NotBlank
        @Size(max = 100)
        String lastName,

        @Email
        @NotBlank
        @Size(max = 320)
        String email,

        // todo: change this in a way that we can get image or appropriate file for it
        @Size(max = 500)
        String avatar

) {
}