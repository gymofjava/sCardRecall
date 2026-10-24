package ir.hamedrostamkhani.backend.exception;

import ir.hamedrostamkhani.backend.auth.presentation.controller.ResetPasswordController;
import ir.hamedrostamkhani.backend.auth.exception.AccountDisabledException;
import ir.hamedrostamkhani.backend.auth.exception.AccountLockedException;
import ir.hamedrostamkhani.backend.auth.exception.AccountPendingException;
import ir.hamedrostamkhani.backend.auth.exception.InvalidPasswordResetTokenException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@ControllerAdvice(
        assignableTypes = ResetPasswordController.class
)
public class ThymeleafExceptionHandler {

    @ExceptionHandler(InvalidPasswordResetTokenException.class)
    public String handleInvalidPasswordResetToken() {

        return "auth/reset-password-invalid";
    }

    @ExceptionHandler({
            AccountPendingException.class,
            AccountDisabledException.class,
            AccountLockedException.class
    })
    public String handleAccountStatus(
            RuntimeException exception,
            Model model
    ) {

        model.addAttribute(
                "error",
                exception.getMessage()
        );

        return "auth/reset-password";
    }

    @ExceptionHandler(Exception.class)
    public String handleUnexpectedException(
            Exception exception,
            Model model
    ) {
         log.error("Unexpected error during password reset.", exception);

        model.addAttribute(
                "error",
                "Something went wrong. Please try again later."
        );

        return "auth/error";
    }
}