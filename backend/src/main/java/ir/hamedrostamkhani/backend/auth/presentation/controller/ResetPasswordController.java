package ir.hamedrostamkhani.backend.auth.presentation.controller;

import ir.hamedrostamkhani.backend.auth.application.AuthService;
import ir.hamedrostamkhani.backend.auth.application.PasswordResetTokenService;
import ir.hamedrostamkhani.backend.auth.presentation.dto.request.ResetPasswordRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class ResetPasswordController {

    private final AuthService authService;
    private final PasswordResetTokenService passwordResetTokenService;

    @GetMapping("/reset-password")
    public String resetPasswordPage(
            @RequestParam String token,
            Model model
    ) {
        passwordResetTokenService.validateToken(token);

        prepareForm(model, token);
        model.addAttribute("resetAction", "/auth/reset-password");

        return "auth/reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(
            @Valid @ModelAttribute("resetPasswordRequest")
            ResetPasswordRequest request,
            BindingResult bindingResult
    ) {

        if (bindingResult.hasErrors()) {
            return "auth/reset-password";
        }

        passwordResetTokenService.validateToken(request.token());
        authService.resetPassword(request);

        return "auth/reset-password-success";
    }

    @GetMapping("/recovery-reset")
    public String recoveryResetPage(
            @RequestParam String token,
            Model model
    ) {
        passwordResetTokenService.validateToken(token);

        prepareForm(model, token);
        model.addAttribute("resetAction", "/auth/recovery-reset");

        return "auth/reset-password";
    }

    @PostMapping("/recovery-reset")
    public String recoveryReset(
            @Valid @ModelAttribute("resetPasswordRequest")
            ResetPasswordRequest request,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            return "auth/reset-password";
        }

        passwordResetTokenService.validateToken(request.token());
        authService.resetSuperAdmin(request);

        return "auth/reset-password-success";
    }

    private void prepareForm(Model model, String token) {
        model.addAttribute(
                "resetPasswordRequest",
                new ResetPasswordRequest(token, "", "")
        );
    }
}
