package ir.hamedrostamkhani.backend.auth.validation;

import ir.hamedrostamkhani.backend.auth.presentation.dto.request.ResetPasswordRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordsMatchValidator
        implements ConstraintValidator<PasswordsMatch, ResetPasswordRequest> {

    @Override
    public boolean isValid(
            ResetPasswordRequest request,
            ConstraintValidatorContext context
    ) {
        if (request == null) {
            return true;
        }

        if (request.newPassword() == null
                || request.confirmPassword() == null) {
            return true;
        }

        return request.newPassword()
                .equals(request.confirmPassword());
    }
}