package com.dayafabricflow.auth.controller;

import com.dayafabricflow.auth.security.SecurityUtils;
import com.dayafabricflow.auth.service.AuthService;
import com.dayafabricflow.common.api.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    public record LoginRequest(@NotBlank String username, @NotBlank String password, String mfaCode) {}
    public record RefreshRequest(@NotBlank String refreshToken) {}
    public record ForgotPasswordRequest(@NotBlank String email) {}
    public record ResetPasswordRequest(@NotBlank String token, @NotBlank String newPassword) {}

    @PostMapping("/login")
    public ApiResponse<AuthService.LoginResult> login(@Valid @RequestBody LoginRequest req, HttpServletRequest http) {
        String ip = http.getRemoteAddr();
        String ua = http.getHeader("User-Agent");
        return ApiResponse.ok("Authenticated", authService.login(req.username(), req.password(), req.mfaCode(), ip, ua));
    }

    @PostMapping("/refresh")
    public ApiResponse<AuthService.LoginResult> refresh(@Valid @RequestBody RefreshRequest req) {
        return ApiResponse.ok(authService.refresh(req.refreshToken()));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        authService.logout(SecurityUtils.currentUserId());
        return ApiResponse.ok("Logged out", null);
    }

    @PostMapping("/forgot-password")
    public ApiResponse<Map<String, String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest req) {
        String token = authService.requestPasswordReset(req.email());
        return ApiResponse.ok("Password reset initiated", Map.of("resetToken", token));
    }

    @PostMapping("/reset-password")
    public ApiResponse<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest req) {
        authService.resetPassword(req.token(), req.newPassword());
        return ApiResponse.ok("Password reset successful", null);
    }

    @GetMapping("/me")
    public ApiResponse<AuthService.UserSummary> me() {
        return ApiResponse.ok(authService.getProfile(SecurityUtils.currentUserId()));
    }

    @PostMapping("/mfa/toggle")
    public ApiResponse<Map<String, Object>> toggleMfa(@RequestParam boolean enable) {
        String code = authService.toggleMfa(SecurityUtils.currentUserId(), enable);
        return ApiResponse.ok("MFA settings updated", Map.of("mfaEnabled", enable, "verificationPin", code == null ? "" : code));
    }
}
