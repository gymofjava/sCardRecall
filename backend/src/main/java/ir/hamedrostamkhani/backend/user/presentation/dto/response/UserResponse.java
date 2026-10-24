package ir.hamedrostamkhani.backend.user.presentation.dto.response;

import ir.hamedrostamkhani.backend.user.domain.model.AccountStatus;
import ir.hamedrostamkhani.backend.user.domain.model.Role;

import java.time.LocalDateTime;

/**
 * Detailed representation of a user exposed through the API.
 */
public record UserResponse(

        Long id,

        String firstName,

        String lastName,

        String avatar,

        String email,

        Role role,

        AccountStatus status,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}