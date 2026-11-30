package com.goldenlife.backend.modules.auth.security;

import com.goldenlife.backend.modules.auth.entity.SecurityAuditLog;
import com.goldenlife.backend.modules.auth.entity.UserLoginHistory;
import com.goldenlife.backend.modules.auth.enums.AuthenticationMethod;
import com.goldenlife.backend.modules.auth.enums.LoginSource;
import com.goldenlife.backend.modules.auth.enums.LoginStatus;
import com.goldenlife.backend.modules.auth.enums.SecurityActionStatus;
import com.goldenlife.backend.modules.auth.enums.SecurityActionType;
import com.goldenlife.backend.modules.auth.repository.SecurityAuditLogRepository;
import com.goldenlife.backend.modules.auth.repository.UserLoginHistoryRepository;
import com.goldenlife.backend.modules.auth.repository.UserOtpRepository;
import com.goldenlife.backend.modules.auth.repository.UserSessionRepository;
import com.goldenlife.backend.modules.auth.validation.AuthInputHelper;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Handles REQUIRES_NEW persistence for security audit logs, login history,
 * OTP attempt counters, and compromised session revocation so security events
 * persist even when the calling authentication operation rolls back on failure.
 */
@Service
public class AuthSecurityAuditService {

    private final SecurityAuditLogRepository securityAuditLogRepository;
    private final UserLoginHistoryRepository loginHistoryRepository;
    private final UserOtpRepository userOtpRepository;
    private final UserSessionRepository userSessionRepository;
    private final UserRepository userRepository;

    public AuthSecurityAuditService(
            SecurityAuditLogRepository securityAuditLogRepository,
            UserLoginHistoryRepository loginHistoryRepository,
            UserOtpRepository userOtpRepository,
            UserSessionRepository userSessionRepository,
            UserRepository userRepository
    ) {
        this.securityAuditLogRepository = securityAuditLogRepository;
        this.loginHistoryRepository = loginHistoryRepository;
        this.userOtpRepository = userOtpRepository;
        this.userSessionRepository = userSessionRepository;
        this.userRepository = userRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordLoginAttempt(
            Long userId,
            String rawIdentifier,
            AuthenticationMethod method,
            LoginStatus status,
            String failureReason,
            AuthRequestMetadata metadata
    ) {
        User user = userId != null ? userRepository.getReferenceById(userId) : null;
        LocalDateTime now = LocalDateTime.now();

        UserLoginHistory history = new UserLoginHistory();
        history.setUser(user);
        history.setLoginIdentifierHash(AuthInputHelper.sha256Hex(AuthInputHelper.normalizeIdentifier(rawIdentifier)));
        history.setAuthenticationMethod(method);
        history.setLoginSource(metadata != null && metadata.loginSource() != null ? metadata.loginSource() : LoginSource.API);
        history.setLoginStatus(status);
        history.setFailureReason(AuthInputHelper.truncate(failureReason, 255));
        history.setIpAddressHash(metadata != null ? AuthInputHelper.sha256Hex(metadata.ipAddress()) : null);
        history.setDeviceType(metadata != null && metadata.deviceType() != null ? metadata.deviceType().name() : null);
        history.setBrowserName(metadata != null ? AuthInputHelper.truncate(metadata.browserName(), 100) : null);
        history.setOperatingSystem(metadata != null ? AuthInputHelper.truncate(metadata.operatingSystem(), 100) : null);
        history.setUserAgent(metadata != null ? AuthInputHelper.truncate(metadata.userAgent(), 500) : null);
        history.setLoginAt(now);
        loginHistoryRepository.save(history);

        SecurityActionStatus actionStatus = switch (status) {
            case SUCCESS -> SecurityActionStatus.SUCCESS;
            case FAILED -> SecurityActionStatus.FAILED;
            case BLOCKED -> SecurityActionStatus.BLOCKED;
        };

        recordSecurityEventInternal(
                user,
                SecurityActionType.LOGIN,
                "USER_SESSION",
                userId,
                status == LoginStatus.SUCCESS ? "Successful authentication" : failureReason,
                actionStatus,
                metadata,
                now
        );
    }

    @Transactional
    public void recordSecurityEvent(
            Long userId,
            SecurityActionType actionType,
            String resourceType,
            Long resourceId,
            String description,
            SecurityActionStatus status,
            AuthRequestMetadata metadata
    ) {
        User user = userId != null ? userRepository.getReferenceById(userId) : null;
        recordSecurityEventInternal(
                user,
                actionType,
                resourceType,
                resourceId,
                description,
                status,
                metadata,
                LocalDateTime.now()
        );
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordOtpFailedAttempt(Long otpId, boolean markUsedBecauseMaxAttempts) {
        userOtpRepository.incrementAttempts(otpId);
        if (markUsedBecauseMaxAttempts) {
            userOtpRepository.findById(otpId).ifPresent(otp -> {
                otp.setUsed(true);
                userOtpRepository.save(otp);
            });
        }
    }

    @Transactional
    public void revokeCompromisedUserSessionsAndAudit(Long userId, Long sessionId, AuthRequestMetadata metadata) {
        LocalDateTime now = LocalDateTime.now();
        userSessionRepository.revokeAllActiveSessionsForUser(userId, now);
        User user = userRepository.getReferenceById(userId);
        recordSecurityEventInternal(
                user,
                SecurityActionType.ACCESS_DENIED,
                "USER_SESSION",
                sessionId,
                "Refresh token reuse detected; all active sessions revoked",
                SecurityActionStatus.BLOCKED,
                metadata,
                now
        );
    }

    private void recordSecurityEventInternal(
            User user,
            SecurityActionType actionType,
            String resourceType,
            Long resourceId,
            String description,
            SecurityActionStatus status,
            AuthRequestMetadata metadata,
            LocalDateTime occurredAt
    ) {
        SecurityAuditLog logEntry = new SecurityAuditLog();
        logEntry.setAuditReference("SEC-" + UUID.randomUUID());
        logEntry.setUser(user);
        logEntry.setActionType(actionType);
        logEntry.setResourceType(AuthInputHelper.truncate(resourceType, 100));
        logEntry.setResourceId(resourceId);
        logEntry.setActionDescription(AuthInputHelper.truncate(description, 1000));
        logEntry.setIpAddressHash(metadata != null ? AuthInputHelper.sha256Hex(metadata.ipAddress()) : null);
        logEntry.setUserAgent(metadata != null ? AuthInputHelper.truncate(metadata.userAgent(), 500) : null);
        logEntry.setActionStatus(status);
        logEntry.setOccurredAt(occurredAt);
        securityAuditLogRepository.save(logEntry);
    }
}
