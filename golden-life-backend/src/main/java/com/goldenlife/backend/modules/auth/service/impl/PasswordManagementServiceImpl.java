package com.goldenlife.backend.modules.auth.service.impl;

import com.goldenlife.backend.modules.auth.dto.request.ForgotPasswordRequest;
import com.goldenlife.backend.modules.auth.dto.request.OtpSendRequest;
import com.goldenlife.backend.modules.auth.dto.request.PasswordChangeRequest;
import com.goldenlife.backend.modules.auth.dto.request.PasswordResetRequest;
import com.goldenlife.backend.modules.auth.dto.response.OtpChallengeResponse;
import com.goldenlife.backend.modules.auth.entity.UserSecuritySetting;
import com.goldenlife.backend.modules.auth.enums.OtpPurpose;
import com.goldenlife.backend.modules.auth.enums.SecurityActionStatus;
import com.goldenlife.backend.modules.auth.enums.SecurityActionType;
import com.goldenlife.backend.modules.auth.exception.AccountNotActiveException;
import com.goldenlife.backend.modules.auth.exception.AuthenticationOperationException;
import com.goldenlife.backend.modules.auth.exception.InvalidCredentialsException;
import com.goldenlife.backend.modules.auth.exception.InvalidTokenException;
import com.goldenlife.backend.modules.auth.repository.UserSecuritySettingRepository;
import com.goldenlife.backend.modules.auth.security.AuthRequestMetadata;
import com.goldenlife.backend.modules.auth.security.AuthSecurityAuditService;
import com.goldenlife.backend.modules.auth.security.AuthSecurityProperties;
import com.goldenlife.backend.modules.auth.service.OtpService;
import com.goldenlife.backend.modules.auth.service.PasswordManagementService;
import com.goldenlife.backend.modules.auth.service.SessionService;
import com.goldenlife.backend.modules.auth.token.JwtClaims;
import com.goldenlife.backend.modules.auth.token.JwtTokenService;
import com.goldenlife.backend.modules.user.dto.response.AuthUserSnapshot;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.service.UserAuthIntegrationService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

@Service
public class PasswordManagementServiceImpl implements PasswordManagementService {

    private final UserRepository userRepository;
    private final UserSecuritySettingRepository securitySettingRepository;
    private final UserAuthIntegrationService userAuthIntegrationService;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final OtpService otpService;
    private final SessionService sessionService;
    private final AuthSecurityProperties properties;
    private final AuthSecurityAuditService auditService;

    public PasswordManagementServiceImpl(
            UserRepository userRepository,
            UserSecuritySettingRepository securitySettingRepository,
            UserAuthIntegrationService userAuthIntegrationService,
            PasswordEncoder passwordEncoder,
            JwtTokenService jwtTokenService,
            OtpService otpService,
            SessionService sessionService,
            AuthSecurityProperties properties,
            AuthSecurityAuditService auditService
    ) {
        this.userRepository = userRepository;
        this.securitySettingRepository = securitySettingRepository;
        this.userAuthIntegrationService = userAuthIntegrationService;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.otpService = otpService;
        this.sessionService = sessionService;
        this.properties = properties;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public void changePassword(Long userId, PasswordChangeRequest request, AuthRequestMetadata metadata) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (user.getAccountStatus() == UserStatus.BLOCKED) {
            throw new AccountNotActiveException("Account is blocked");
        }

        if (user.getPasswordHash() == null
                || !passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            auditService.recordSecurityEvent(
                    userId,
                    SecurityActionType.OTHER,
                    "USER_PASSWORD",
                    userId,
                    "Password change failed due to incorrect current password",
                    SecurityActionStatus.FAILED,
                    metadata
            );
            throw new InvalidCredentialsException("Current password is incorrect");
        }

        if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
            throw new AuthenticationOperationException("New password must be different from the current password");
        }

        updatePasswordAndRevokeSessions(user, request.newPassword(), "Password changed by user", metadata);
    }

    @Override
    @Transactional
    public OtpChallengeResponse forgotPassword(ForgotPasswordRequest request, AuthRequestMetadata metadata) {
        Optional<AuthUserSnapshot> snapshotOpt = userAuthIntegrationService.findByLoginIdentifier(request.identifier());
        if (snapshotOpt.isEmpty() || snapshotOpt.get().accountStatus() == UserStatus.BLOCKED) {
            return new OtpChallengeResponse(
                    OtpPurpose.PASSWORD_RESET,
                    "****",
                    properties.getOtp().getExpirationSeconds(),
                    properties.getOtp().getResendCooldownSeconds(),
                    false,
                    "ACCEPTED",
                    "If a matching eligible account exists, a password reset OTP challenge has been initiated."
            );
        }

        AuthUserSnapshot snapshot = snapshotOpt.get();
        return otpService.sendOtp(
                new OtpSendRequest(snapshot.mobileNumber(), OtpPurpose.PASSWORD_RESET),
                metadata
        );
    }

    @Override
    @Transactional
    public void resetPassword(PasswordResetRequest request, AuthRequestMetadata metadata) {
        JwtClaims claims = jwtTokenService.parseAndValidatePasswordResetToken(request.resetToken());
        User user = userRepository.findById(claims.userId())
                .orElseThrow(() -> new InvalidTokenException("Invalid password reset token"));

        if (user.getAccountStatus() == UserStatus.BLOCKED) {
            throw new AccountNotActiveException("Account is blocked");
        }

        // Single-use check: reject reset tokens issued at or before the last password change
        Optional<UserSecuritySetting> settingOpt = securitySettingRepository.findByUser_UserId(user.getUserId());
        if (settingOpt.isPresent() && settingOpt.get().getLastPasswordChangedAt() != null && claims.issuedAt() != null) {
            LocalDateTime tokenIssued = LocalDateTime.ofInstant(claims.issuedAt(), ZoneId.systemDefault());
            if (!tokenIssued.isAfter(settingOpt.get().getLastPasswordChangedAt())) {
                throw new InvalidTokenException("Password reset token has already been used");
            }
        }

        updatePasswordAndRevokeSessions(user, request.newPassword(), "Password reset completed", metadata);
    }

    private void updatePasswordAndRevokeSessions(
            User user,
            String rawNewPassword,
            String auditDescription,
            AuthRequestMetadata metadata
    ) {
        LocalDateTime now = LocalDateTime.now();
        user.setPasswordHash(passwordEncoder.encode(rawNewPassword));
        userRepository.save(user);

        UserSecuritySetting setting = securitySettingRepository.findByUser_UserId(user.getUserId())
                .orElseGet(() -> new UserSecuritySetting(user));
        setting.setLastPasswordChangedAt(now);
        setting.setPasswordChangeRequired(false);
        securitySettingRepository.save(setting);

        sessionService.revokeAllSessions(user.getUserId(), metadata);

        auditService.recordSecurityEvent(
                user.getUserId(),
                SecurityActionType.OTHER,
                "USER_PASSWORD",
                user.getUserId(),
                auditDescription,
                SecurityActionStatus.SUCCESS,
                metadata
        );
    }
}
