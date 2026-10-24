package ir.hamedrostamkhani.backend.auth.presentation.controller;

import ir.hamedrostamkhani.backend.auth.presentation.dto.request.*;
import ir.hamedrostamkhani.backend.dto.response.ApiMessageResponse;
import ir.hamedrostamkhani.backend.auth.presentation.dto.response.AuthResponse;
import ir.hamedrostamkhani.backend.auth.application.CurrentUserProvider;
import ir.hamedrostamkhani.backend.auth.application.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final CurrentUserProvider currentUserProvider;

    @PostMapping("/register")
    public ResponseEntity<ApiMessageResponse> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        authService.register(request);
        var response = new ApiMessageResponse(
                "Registration successful. Your account is pending approval."
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // todo: Add rate limit for this endpoint (1 request in 5 minutes)
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(
                authService.login(
                        request,
                        getClientIp(httpRequest)
                )
        );
    }

    // todo: Add rate limit for this endpoint (1 request in 5 minutes)
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @Valid @RequestBody RefreshTokenRequest request
    ) {
        return ResponseEntity.ok(
                authService.refresh(request.refreshToken())
        );
    }

    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> logout(
            @Valid @RequestBody RefreshTokenRequest request,
            HttpServletRequest httpRequest
    ) {

        authService.logout(
                request.refreshToken(),
                httpRequest.getRemoteAddr()
        );

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        authService.changePassword(
                currentUserProvider.getCurrentUserId(),
                request
        );

        return ResponseEntity.noContent().build();
    }

    // todo: Add rate limit for this endpoint
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiMessageResponse> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request,
            HttpServletRequest httpRequest
    ) {
        authService.forgotPassword(
                request,
                httpRequest.getRemoteAddr()
        );
        var response = new ApiMessageResponse(
                "If an account exists for this email, a password reset link has been sent."
        );
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    // todo: Add rate limit for this endpoint (1 request in 5 minutes)
    @PostMapping("/recovery")
    public ResponseEntity<Void> recoverSuperAdmin(
            HttpServletRequest httpRequest
    ) {
        authService.recoverSuperAdmin(
                httpRequest.getRemoteAddr()
        );
        return ResponseEntity
                .noContent()
                .build();
    }

    private String getClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");

        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }

        return request.getRemoteAddr();
    }
}