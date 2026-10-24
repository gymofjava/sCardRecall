package ir.hamedrostamkhani.backend.user.presentation.dto.response;

import ir.hamedrostamkhani.backend.user.domain.model.AccountStatus;
import ir.hamedrostamkhani.backend.user.domain.model.Role;

/**
 * Lightweight user representation intended for collection endpoints.
 */
public record UserSummaryResponse(

        Long id,

        String firstName,

        String lastName,

        String email,

        Role role,

        AccountStatus status

) {
}