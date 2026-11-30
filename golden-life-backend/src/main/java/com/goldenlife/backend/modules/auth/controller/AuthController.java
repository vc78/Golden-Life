package com.goldenlife.backend.modules.auth.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.auth.dto.request.ForgotPasswordRequest;
import com.goldenlife.backend.modules.auth.dto.request.GoogleLoginRequest;
import com.goldenlife.backend.modules.auth.dto.request.LoginRequest;
import com.goldenlife.backend.modules.auth.dto.request.LogoutRequest;
import com.goldenlife.backend.modules.auth.dto.request.OtpSendRequest;
import com.goldenlife.backend.modules.auth.dto.request.OtpVerifyRequest;
import com.goldenlife.backend.modules.auth.dto.request.PasswordChangeRequest;
import com.goldenlife.backend.modules.auth.dto.request.PasswordResetRequest;
import com.goldenlife.backend.modules.auth.dto.request.RefreshTokenRequest;
import com.goldenlife.backend.modules.auth.dto.request.VerifyEmailRequest;
import com.goldenlife.backend.modules.auth.dto.request.VerifyMobileRequest;
import com.goldenlife.backend.modules.auth.dto.response.AuthenticatedUserResponse;
import com.goldenlife.backend.modules.auth.dto.response.LoginResponse;
import com.goldenlife.backend.modules.auth.dto.response.OtpChallengeResponse;
import com.goldenlife.backend.modules.auth.dto.response.OtpVerificationResponse;
import com.goldenlife.backend.modules.auth.dto.response.SessionResponse;
import com.goldenlife.backend.modules.auth.dto.response.TokenResponse;
import com.goldenlife.backend.modules.auth.enums.DeviceType;
import com.goldenlife.backend.modules.auth.enums.LoginSource;
import com.goldenlife.backend.modules.auth.security.AuthRequestMetadata;
import com.goldenlife.backend.modules.auth.service.AuthService;
import com.goldenlife.backend.modules.auth.service.OtpService;
import com.goldenlife.backend.modules.auth.service.PasswordManagementService;
import com.goldenlife.backend.modules.auth.service.SessionService;
import com.goldenlife.backend.modules.user.dto.response.UserStatusResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final OtpService otpService;
    private final SessionService sessionService;
    private final PasswordManagementService passwordManagementService;

    public AuthController(
            AuthService authService,
            OtpService otpService,
            SessionService sessionService,
            PasswordManagementService passwordManagementService
    ) {
        this.authService = authService;
        this.otpService = otpService;
        this.sessionService = sessionService;
        this.passwordManagementService = passwordManagementService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest servletRequest
    ) {
        AuthRequestMetadata metadata = new AuthRequestMetadata(
                extractClientIp(servletRequest),
                servletRequest.getHeader(HttpHeaders.USER_AGENT),
                request.deviceName(),
                request.deviceType(),
                request.operatingSystem(),
                request.browserName(),
                request.deviceIdentifier(),
                request.loginSource()
        );
        LoginResponse response = authService.login(request, metadata);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @PostMapping("/google")
    public ResponseEntity<ApiResponse<LoginResponse>> loginWithGoogle(
            @Valid @RequestBody GoogleLoginRequest request,
            HttpServletRequest servletRequest
    ) {
        AuthRequestMetadata metadata = new AuthRequestMetadata(
                extractClientIp(servletRequest),
                servletRequest.getHeader(HttpHeaders.USER_AGENT),
                request.deviceName(),
                request.deviceType(),
                request.operatingSystem(),
                request.browserName(),
                request.deviceIdentifier(),
                request.loginSource()
        );
        LoginResponse response = authService.loginWithGoogle(request, metadata);
        return ResponseEntity.ok(ApiResponse.success("Google login successful", response));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<TokenResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request,
            HttpServletRequest servletRequest
    ) {
        TokenResponse response = authService.refresh(request, extractBasicMetadata(servletRequest));
        return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully", response));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestBody(required = false) LogoutRequest request,
            Authentication authentication,
            HttpServletRequest servletRequest
    ) {
        authService.logout(authentication, request, extractBasicMetadata(servletRequest));
        return ResponseEntity.ok(ApiResponse.success("Logged out successfully", null));
    }

    @PostMapping("/logout-all")
    public ResponseEntity<ApiResponse<Void>> logoutAll(
            Authentication authentication,
            HttpServletRequest servletRequest
    ) {
        authService.logoutAll(authentication, extractBasicMetadata(servletRequest));
        return ResponseEntity.ok(ApiResponse.success("All active sessions revoked", null));
    }

    @PostMapping("/otp/send")
    public ResponseEntity<ApiResponse<OtpChallengeResponse>> sendOtp(
            @Valid @RequestBody OtpSendRequest request,
            HttpServletRequest servletRequest
    ) {
        OtpChallengeResponse response = otpService.sendOtp(request, extractBasicMetadata(servletRequest));
        return ResponseEntity.ok(ApiResponse.success("OTP request processed", response));
    }

    @PostMapping("/otp/verify")
    public ResponseEntity<ApiResponse<OtpVerificationResponse>> verifyOtp(
            @Valid @RequestBody OtpVerifyRequest request,
            HttpServletRequest servletRequest
    ) {
        OtpVerificationResponse response = otpService.verifyOtp(request, extractBasicMetadata(servletRequest));
        return ResponseEntity.ok(ApiResponse.success("OTP verified", response));
    }

    @PostMapping("/verify-mobile")
    public ResponseEntity<ApiResponse<OtpVerificationResponse>> verifyMobile(
            @Valid @RequestBody VerifyMobileRequest request,
            HttpServletRequest servletRequest
    ) {
        OtpVerificationResponse response = authService.verifyMobile(request, extractBasicMetadata(servletRequest));
        return ResponseEntity.ok(ApiResponse.success("Mobile verification completed", response));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<ApiResponse<UserStatusResponse>> verifyEmail(
            @Valid @RequestBody VerifyEmailRequest request,
            HttpServletRequest servletRequest
    ) {
        UserStatusResponse response = authService.verifyEmail(request, extractBasicMetadata(servletRequest));
        return ResponseEntity.ok(ApiResponse.success("Email verification completed", response));
    }

    @PostMapping("/password/change")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody PasswordChangeRequest request,
            Authentication authentication,
            HttpServletRequest servletRequest
    ) {
        Long userId = authService.resolveAuthenticatedUserId(authentication);
        passwordManagementService.changePassword(userId, request, extractBasicMetadata(servletRequest));
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully. Please log in again.", null));
    }

    @PostMapping("/password/forgot")
    public ResponseEntity<ApiResponse<OtpChallengeResponse>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request,
            HttpServletRequest servletRequest
    ) {
        OtpChallengeResponse response = passwordManagementService.forgotPassword(
                request,
                extractBasicMetadata(servletRequest)
        );
        return ResponseEntity.ok(ApiResponse.success("Password recovery initiated", response));
    }

    @PostMapping("/password/reset")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody PasswordResetRequest request,
            HttpServletRequest servletRequest
    ) {
        passwordManagementService.resetPassword(request, extractBasicMetadata(servletRequest));
        return ResponseEntity.ok(ApiResponse.success("Password reset successfully", null));
    }

    @GetMapping("/sessions")
    public ResponseEntity<ApiResponse<List<SessionResponse>>> listActiveSessions(
            @PageableDefault(size = 20) Pageable pageable,
            Authentication authentication
    ) {
        Long userId = authService.resolveAuthenticatedUserId(authentication);
        Long currentSessionId = authService.resolveCurrentSessionId(authentication);
        List<SessionResponse> sessions = sessionService.listActiveSessions(userId, currentSessionId, pageable);
        return ResponseEntity.ok(ApiResponse.success("Active sessions retrieved", sessions));
    }

    @DeleteMapping("/sessions/{sessionId:\\d+}")
    public ResponseEntity<Void> revokeSession(
            @PathVariable Long sessionId,
            Authentication authentication,
            HttpServletRequest servletRequest
    ) {
        Long userId = authService.resolveAuthenticatedUserId(authentication);
        sessionService.revokeSession(userId, sessionId, extractBasicMetadata(servletRequest));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<AuthenticatedUserResponse>> getCurrentIdentity(
            Authentication authentication
    ) {
        AuthenticatedUserResponse response = authService.getCurrentIdentity(authentication);
        return ResponseEntity.ok(ApiResponse.success("Authenticated identity retrieved", response));
    }

    private AuthRequestMetadata extractBasicMetadata(HttpServletRequest request) {
        return new AuthRequestMetadata(
                extractClientIp(request),
                request.getHeader(HttpHeaders.USER_AGENT),
                null,
                DeviceType.OTHER,
                null,
                null,
                request.getHeader("X-Device-Id"),
                LoginSource.API
        );
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            int commaIdx = forwarded.indexOf(',');
            return (commaIdx > 0 ? forwarded.substring(0, commaIdx) : forwarded).trim();
        }
        return request.getRemoteAddr();
    }
}
