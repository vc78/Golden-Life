package com.goldenlife.backend.modules.auth.service.impl;

import com.goldenlife.backend.modules.auth.dto.request.GoogleLoginRequest;
import com.goldenlife.backend.modules.auth.dto.request.LoginRequest;
import com.goldenlife.backend.modules.auth.google.GoogleIdTokenVerifier;
import com.goldenlife.backend.modules.auth.google.GoogleTokenClaims;
import com.goldenlife.backend.modules.auth.dto.request.LogoutRequest;
import com.goldenlife.backend.modules.auth.dto.request.OtpVerifyRequest;
import com.goldenlife.backend.modules.auth.dto.request.RefreshTokenRequest;
import com.goldenlife.backend.modules.auth.dto.request.VerifyEmailRequest;
import com.goldenlife.backend.modules.auth.dto.request.VerifyMobileRequest;
import com.goldenlife.backend.modules.auth.dto.response.AuthenticatedUserResponse;
import com.goldenlife.backend.modules.auth.dto.response.LoginResponse;
import com.goldenlife.backend.modules.auth.dto.response.OtpVerificationResponse;
import com.goldenlife.backend.modules.auth.dto.response.TokenResponse;
import com.goldenlife.backend.modules.auth.entity.UserLoginHistory;
import com.goldenlife.backend.modules.auth.enums.AuthenticationMethod;
import com.goldenlife.backend.modules.auth.enums.LoginStatus;
import com.goldenlife.backend.modules.auth.enums.OtpPurpose;
import com.goldenlife.backend.modules.auth.exception.AccountNotActiveException;
import com.goldenlife.backend.modules.auth.exception.AuthRateLimitExceededException;
import com.goldenlife.backend.modules.auth.exception.AuthenticationOperationException;
import com.goldenlife.backend.modules.auth.exception.InvalidCredentialsException;
import com.goldenlife.backend.modules.auth.exception.InvalidTokenException;
import com.goldenlife.backend.modules.auth.mapper.AuthMapper;
import com.goldenlife.backend.modules.auth.principal.GoldenLifeUserPrincipal;
import com.goldenlife.backend.modules.auth.repository.UserLoginHistoryRepository;
import com.goldenlife.backend.modules.auth.security.AuthRequestMetadata;
import com.goldenlife.backend.modules.auth.security.AuthSecurityAuditService;
import com.goldenlife.backend.modules.auth.security.AuthSecurityProperties;
import com.goldenlife.backend.modules.auth.service.AuthService;
import com.goldenlife.backend.modules.auth.service.OtpService;
import com.goldenlife.backend.modules.auth.service.SessionService;
import com.goldenlife.backend.modules.auth.token.JwtClaims;
import com.goldenlife.backend.modules.auth.token.JwtTokenService;
import com.goldenlife.backend.modules.auth.validation.AuthInputHelper;
import com.goldenlife.backend.modules.user.dto.response.AuthUserSnapshot;
import com.goldenlife.backend.modules.user.dto.response.UserStatusResponse;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.service.UserAuthIntegrationService;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserAuthIntegrationService userAuthIntegrationService;
    private final UserLoginHistoryRepository loginHistoryRepository;
    private final PasswordEncoder passwordEncoder;
    private final SessionService sessionService;
    private final OtpService otpService;
    private final JwtTokenService jwtTokenService;
    private final AuthSecurityProperties properties;
    private final AuthSecurityAuditService auditService;
    private final AuthMapper authMapper;
    private final GoogleIdTokenVerifier googleIdTokenVerifier;

    public AuthServiceImpl(
            UserAuthIntegrationService userAuthIntegrationService,
            UserLoginHistoryRepository loginHistoryRepository,
            PasswordEncoder passwordEncoder,
            SessionService sessionService,
            OtpService otpService,
            JwtTokenService jwtTokenService,
            AuthSecurityProperties properties,
            AuthSecurityAuditService auditService,
            AuthMapper authMapper,
            GoogleIdTokenVerifier googleIdTokenVerifier
    ) {
        this.userAuthIntegrationService = userAuthIntegrationService;
        this.loginHistoryRepository = loginHistoryRepository;
        this.passwordEncoder = passwordEncoder;
        this.sessionService = sessionService;
        this.otpService = otpService;
        this.jwtTokenService = jwtTokenService;
        this.properties = properties;
        this.auditService = auditService;
        this.authMapper = authMapper;
        this.googleIdTokenVerifier = googleIdTokenVerifier;
    }

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request, AuthRequestMetadata metadata) {
        String normalizedIdentifier = AuthInputHelper.normalizeIdentifier(request.identifier());
        if (normalizedIdentifier == null || normalizedIdentifier.isBlank()) {
            throw new InvalidCredentialsException("Invalid credentials");
        }

        String identifierHash = AuthInputHelper.sha256Hex(normalizedIdentifier);
        Optional<AuthUserSnapshot> snapshotOpt = userAuthIntegrationService.findByLoginIdentifier(normalizedIdentifier);
        Long userId = snapshotOpt.map(AuthUserSnapshot::userId).orElse(null);

        enforceBruteForceLockout(userId, identifierHash, normalizedIdentifier, metadata);

        if (snapshotOpt.isEmpty()) {
            auditService.recordLoginAttempt(
                    null,
                    normalizedIdentifier,
                    AuthenticationMethod.PASSWORD,
                    LoginStatus.FAILED,
                    "Invalid credentials",
                    metadata
            );
            throw new InvalidCredentialsException("Invalid credentials");
        }

        AuthUserSnapshot snapshot = snapshotOpt.get();
        if (snapshot.passwordHash() == null
                || !passwordEncoder.matches(request.password(), snapshot.passwordHash())) {
            auditService.recordLoginAttempt(
                    snapshot.userId(),
                    normalizedIdentifier,
                    AuthenticationMethod.PASSWORD,
                    LoginStatus.FAILED,
                    "Invalid password",
                    metadata
            );
            throw new InvalidCredentialsException("Invalid credentials");
        }

        if (snapshot.accountStatus() == UserStatus.BLOCKED) {
            auditService.recordLoginAttempt(
                    snapshot.userId(),
                    normalizedIdentifier,
                    AuthenticationMethod.PASSWORD,
                    LoginStatus.BLOCKED,
                    "Account is blocked",
                    metadata
            );
            throw new AccountNotActiveException("Account is blocked. Please contact support.");
        }

        if (snapshot.accountStatus() == UserStatus.INACTIVE) {
            auditService.recordLoginAttempt(
                    snapshot.userId(),
                    normalizedIdentifier,
                    AuthenticationMethod.PASSWORD,
                    LoginStatus.FAILED,
                    "Account is inactive",
                    metadata
            );
            throw new AccountNotActiveException("Account is inactive.");
        }

        if (snapshot.accountStatus() == UserStatus.PENDING_VERIFICATION) {
            auditService.recordLoginAttempt(
                    snapshot.userId(),
                    normalizedIdentifier,
                    AuthenticationMethod.PASSWORD,
                    LoginStatus.FAILED,
                    "Account verification pending",
                    metadata
            );
            throw new AccountNotActiveException("Account verification is pending. Please verify your mobile or email.");
        }

        auditService.recordLoginAttempt(
                snapshot.userId(),
                normalizedIdentifier,
                AuthenticationMethod.PASSWORD,
                LoginStatus.SUCCESS,
                null,
                metadata
        );

        TokenResponse tokens = sessionService.createSessionAndIssueTokens(snapshot, metadata);
        AuthenticatedUserResponse userResponse = authMapper.toAuthenticatedUserResponse(snapshot, tokens.sessionId());
        return new LoginResponse(userResponse, tokens);
    }

    @Override
    @Transactional
    public LoginResponse loginWithGoogle(GoogleLoginRequest request, AuthRequestMetadata metadata) {
        GoogleTokenClaims claims = googleIdTokenVerifier.verify(request.idToken());
        AuthUserSnapshot snapshot = userAuthIntegrationService.findOrCreateGoogleUser(
                claims.email(),
                claims.fullName(),
                claims.emailVerified()
        );

        if (snapshot.accountStatus() == UserStatus.BLOCKED) {
            auditService.recordLoginAttempt(
                    snapshot.userId(),
                    claims.email(),
                    AuthenticationMethod.GOOGLE,
                    LoginStatus.BLOCKED,
                    "Account is blocked",
                    metadata
            );
            throw new AccountNotActiveException("Account is blocked. Please contact support.");
        }
        if (snapshot.accountStatus() == UserStatus.INACTIVE) {
            auditService.recordLoginAttempt(
                    snapshot.userId(),
                    claims.email(),
                    AuthenticationMethod.GOOGLE,
                    LoginStatus.FAILED,
                    "Account is inactive",
                    metadata
            );
            throw new AccountNotActiveException("Account is inactive.");
        }

        auditService.recordLoginAttempt(
                snapshot.userId(),
                claims.email(),
                AuthenticationMethod.GOOGLE,
                LoginStatus.SUCCESS,
                null,
                metadata
        );

        TokenResponse tokens = sessionService.createSessionAndIssueTokens(snapshot, metadata);
        AuthenticatedUserResponse userResponse = authMapper.toAuthenticatedUserResponse(snapshot, tokens.sessionId());
        return new LoginResponse(userResponse, tokens);
    }

    @Override
    @Transactional(noRollbackFor = com.goldenlife.backend.modules.auth.exception.RefreshTokenReuseException.class)
    public TokenResponse refresh(RefreshTokenRequest request, AuthRequestMetadata metadata) {
        return sessionService.refreshTokens(request.refreshToken(), metadata);
    }

    @Override
    @Transactional
    public void logout(Authentication authentication, LogoutRequest request, AuthRequestMetadata metadata) {
        Long userId = resolveAuthenticatedUserId(authentication);
        if (request != null && request.refreshToken() != null && !request.refreshToken().isBlank()) {
            sessionService.revokeSessionByRefreshToken(userId, request.refreshToken(), metadata);
            return;
        }
        Long sessionId = resolveCurrentSessionId(authentication);
        if (sessionId != null) {
            sessionService.revokeSession(userId, sessionId, metadata);
            return;
        }
        throw new AuthenticationOperationException("Refresh token or active session context is required to logout");
    }

    @Override
    @Transactional
    public void logoutAll(Authentication authentication, AuthRequestMetadata metadata) {
        Long userId = resolveAuthenticatedUserId(authentication);
        sessionService.revokeAllSessions(userId, metadata);
    }

    @Override
    @Transactional
    public OtpVerificationResponse verifyMobile(VerifyMobileRequest request, AuthRequestMetadata metadata) {
        return otpService.verifyOtp(
                new OtpVerifyRequest(request.mobileNumber(), request.otp(), OtpPurpose.MOBILE_VERIFICATION),
                metadata
        );
    }

    @Override
    @Transactional
    public UserStatusResponse verifyEmail(VerifyEmailRequest request, AuthRequestMetadata metadata) {
        JwtClaims claims = jwtTokenService.parseAndValidateEmailVerificationToken(request.verificationToken());
        AuthUserSnapshot snapshot = userAuthIntegrationService.findByUserId(claims.userId())
                .orElseThrow(() -> new InvalidTokenException("Account associated with verification token not found"));

        if (snapshot.email() == null || !snapshot.email().equalsIgnoreCase(claims.email())) {
            throw new InvalidTokenException("Verification token email does not match current account email");
        }
        if (snapshot.emailVerified()) {
            throw new AuthenticationOperationException("Email address is already verified");
        }
        return userAuthIntegrationService.markEmailVerified(snapshot.userId());
    }

    @Override
    @Transactional(readOnly = true)
    public AuthenticatedUserResponse getCurrentIdentity(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof GoldenLifeUserPrincipal principal) {
            return authMapper.toAuthenticatedUserResponse(principal);
        }
        Long userId = resolveAuthenticatedUserId(authentication);
        AuthUserSnapshot snapshot = userAuthIntegrationService.findByUserId(userId)
                .orElseThrow(() -> new AuthenticationCredentialsNotFoundException("Authenticated user not found"));
        return authMapper.toAuthenticatedUserResponse(snapshot, null);
    }

    @Override
    @Transactional(readOnly = true)
    public Long resolveAuthenticatedUserId(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || "anonymousUser".equalsIgnoreCase(authentication.getName())) {
            throw new AuthenticationCredentialsNotFoundException("Authentication is required");
        }
        if (authentication.getPrincipal() instanceof GoldenLifeUserPrincipal principal) {
            return principal.getUserId();
        }
        return userAuthIntegrationService.findByLoginIdentifier(authentication.getName())
                .map(AuthUserSnapshot::userId)
                .orElseThrow(() -> new AuthenticationCredentialsNotFoundException("Authenticated user not found"));
    }

    @Override
    public Long resolveCurrentSessionId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof GoldenLifeUserPrincipal principal) {
            return principal.getSessionId();
        }
        return null;
    }

    private void enforceBruteForceLockout(
            Long userId,
            String identifierHash,
            String normalizedIdentifier,
            AuthRequestMetadata metadata
    ) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime windowStart = now.minusMinutes(properties.getLockout().getLockoutWindowMinutes());

        LocalDateTime effectiveStart = windowStart;
        Optional<UserLoginHistory> lastSuccess = userId != null
                ? loginHistoryRepository.findTopByUser_UserIdAndLoginStatusOrderByLoginAtDesc(userId, LoginStatus.SUCCESS)
                : loginHistoryRepository.findTopByLoginIdentifierHashAndLoginStatusOrderByLoginAtDesc(identifierHash, LoginStatus.SUCCESS);

        if (lastSuccess.isPresent() && lastSuccess.get().getLoginAt().isAfter(effectiveStart)) {
            effectiveStart = lastSuccess.get().getLoginAt();
        }

        long failedAttempts = userId != null
                ? loginHistoryRepository.countByUser_UserIdAndLoginStatusAndLoginAtAfter(userId, LoginStatus.FAILED, effectiveStart)
                : loginHistoryRepository.countByLoginIdentifierHashAndLoginStatusAndLoginAtAfter(identifierHash, LoginStatus.FAILED, effectiveStart);

        if (failedAttempts >= properties.getLockout().getMaxFailedAttempts()) {
            auditService.recordLoginAttempt(
                    userId,
                    normalizedIdentifier,
                    AuthenticationMethod.PASSWORD,
                    LoginStatus.BLOCKED,
                    "Temporary lockout due to repeated failed login attempts",
                    metadata
            );
            throw new AuthRateLimitExceededException(
                    "Too many failed login attempts. Please try again after "
                            + properties.getLockout().getLockoutWindowMinutes() + " minutes."
            );
        }
    }
}
