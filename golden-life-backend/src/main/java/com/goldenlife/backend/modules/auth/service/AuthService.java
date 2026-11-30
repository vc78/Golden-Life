package com.goldenlife.backend.modules.auth.service;

import com.goldenlife.backend.modules.auth.dto.request.GoogleLoginRequest;
import com.goldenlife.backend.modules.auth.dto.request.LoginRequest;
import com.goldenlife.backend.modules.auth.dto.request.LogoutRequest;
import com.goldenlife.backend.modules.auth.dto.request.RefreshTokenRequest;
import com.goldenlife.backend.modules.auth.dto.request.VerifyEmailRequest;
import com.goldenlife.backend.modules.auth.dto.request.VerifyMobileRequest;
import com.goldenlife.backend.modules.auth.dto.response.AuthenticatedUserResponse;
import com.goldenlife.backend.modules.auth.dto.response.LoginResponse;
import com.goldenlife.backend.modules.auth.dto.response.OtpVerificationResponse;
import com.goldenlife.backend.modules.auth.dto.response.TokenResponse;
import com.goldenlife.backend.modules.auth.security.AuthRequestMetadata;
import com.goldenlife.backend.modules.user.dto.response.UserStatusResponse;
import org.springframework.security.core.Authentication;

public interface AuthService {

    LoginResponse login(LoginRequest request, AuthRequestMetadata metadata);

    LoginResponse loginWithGoogle(GoogleLoginRequest request, AuthRequestMetadata metadata);

    TokenResponse refresh(RefreshTokenRequest request, AuthRequestMetadata metadata);

    void logout(Authentication authentication, LogoutRequest request, AuthRequestMetadata metadata);

    void logoutAll(Authentication authentication, AuthRequestMetadata metadata);

    OtpVerificationResponse verifyMobile(VerifyMobileRequest request, AuthRequestMetadata metadata);

    UserStatusResponse verifyEmail(VerifyEmailRequest request, AuthRequestMetadata metadata);

    AuthenticatedUserResponse getCurrentIdentity(Authentication authentication);

    Long resolveAuthenticatedUserId(Authentication authentication);

    Long resolveCurrentSessionId(Authentication authentication);
}
