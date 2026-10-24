package ir.hamedrostamkhani.backend.user.presentation.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/**
 * Request payload used to update a user's profile information.
 *
 * <p>Authentication credentials and account role are intentionally excluded.
 * They are managed through dedicated operations.</p>
 */
public record UpdateUserRequest(

        @Size(max = 100)
        String firstName,

        @Size(max = 100)
        String lastName,

        @Email
        @Size(max = 320)
        String email,

        // todo: change this to get file or image
        @Size(max = 500)
        String avatar

) {
}