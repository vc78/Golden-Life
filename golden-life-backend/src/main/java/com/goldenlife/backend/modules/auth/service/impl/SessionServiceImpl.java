package com.goldenlife.backend.modules.auth.service.impl;

import com.goldenlife.backend.modules.auth.constants.AuthConstants;
import com.goldenlife.backend.modules.auth.dto.response.SessionResponse;
import com.goldenlife.backend.modules.auth.dto.response.TokenResponse;
import com.goldenlife.backend.modules.auth.entity.UserDevice;
import com.goldenlife.backend.modules.auth.entity.UserSession;
import com.goldenlife.backend.modules.auth.enums.DeviceType;
import com.goldenlife.backend.modules.auth.enums.SecurityActionStatus;
import com.goldenlife.backend.modules.auth.enums.SecurityActionType;
import com.goldenlife.backend.modules.auth.exception.AccountNotActiveException;
import com.goldenlife.backend.modules.auth.exception.InvalidTokenException;
import com.goldenlife.backend.modules.auth.exception.RefreshTokenReuseException;
import com.goldenlife.backend.modules.auth.exception.SessionNotFoundException;
import com.goldenlife.backend.modules.auth.exception.TokenExpiredException;
import com.goldenlife.backend.modules.auth.mapper.AuthMapper;
import com.goldenlife.backend.modules.auth.repository.UserDeviceRepository;
import com.goldenlife.backend.modules.auth.repository.UserSessionRepository;
import com.goldenlife.backend.modules.auth.security.AuthRequestMetadata;
import com.goldenlife.backend.modules.auth.security.AuthSecurityAuditService;
import com.goldenlife.backend.modules.auth.security.AuthSecurityProperties;
import com.goldenlife.backend.modules.auth.service.SessionService;
import com.goldenlife.backend.modules.auth.token.JwtTokenService;
import com.goldenlife.backend.modules.auth.validation.AuthInputHelper;
import com.goldenlife.backend.modules.user.dto.response.AuthUserSnapshot;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class SessionServiceImpl implements SessionService {

    private static final Logger log = LoggerFactory.getLogger(SessionServiceImpl.class);
    private static final int MAX_SESSIONS_PAGE_SIZE = 50;

    private final UserSessionRepository sessionRepository;
    private final UserDeviceRepository deviceRepository;
    private final UserRepository userRepository;
    private final com.goldenlife.backend.modules.user.service.UserAuthIntegrationService userAuthIntegrationService;
    private final JwtTokenService jwtTokenService;
    private final AuthSecurityProperties properties;
    private final AuthSecurityAuditService auditService;
    private final AuthMapper authMapper;

    public SessionServiceImpl(
            UserSessionRepository sessionRepository,
            UserDeviceRepository deviceRepository,
            UserRepository userRepository,
            com.goldenlife.backend.modules.user.service.UserAuthIntegrationService userAuthIntegrationService,
            JwtTokenService jwtTokenService,
            AuthSecurityProperties properties,
            AuthSecurityAuditService auditService,
            AuthMapper authMapper
    ) {
        this.sessionRepository = sessionRepository;
        this.deviceRepository = deviceRepository;
        this.userRepository = userRepository;
        this.userAuthIntegrationService = userAuthIntegrationService;
        this.jwtTokenService = jwtTokenService;
        this.properties = properties;
        this.auditService = auditService;
        this.authMapper = authMapper;
    }

    @Override
    @Transactional
    public TokenResponse createSessionAndIssueTokens(AuthUserSnapshot userSnapshot, AuthRequestMetadata metadata) {
        User user = userRepository.getReferenceById(userSnapshot.userId());
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime refreshExpiry = now.plusSeconds(properties.getJwt().getRefreshTokenExpirationSeconds());

        UserSession session = new UserSession();
        session.setUser(user);
        session.setSessionTokenHash("PENDING-" + UUID.randomUUID());
        session.setDeviceName(metadata != null ? AuthInputHelper.truncate(metadata.deviceName(), 150) : null);
        session.setIpAddress(metadata != null ? AuthInputHelper.truncate(metadata.ipAddress(), 45) : null);
        session.setUserAgent(metadata != null ? AuthInputHelper.truncate(metadata.userAgent(), 500) : null);
        session.setExpiresAt(refreshExpiry);
        session.setLastActivityAt(now);

        UserSession savedSession = sessionRepository.saveAndFlush(session);

        String rawRefreshToken = formatRefreshToken(savedSession.getSessionId(), AuthInputHelper.generateSecureRandomToken(48));
        savedSession.setSessionTokenHash(AuthInputHelper.sha256Hex(rawRefreshToken));
        sessionRepository.save(savedSession);

        recordOrUpdateDevice(user, metadata, now);

        String accessToken = jwtTokenService.generateAccessToken(
                userSnapshot.userId(),
                userSnapshot.mobileNumber(),
                savedSession.getSessionId(),
                userSnapshot.roles().stream().sorted().toList(),
                userSnapshot.permissions().stream().sorted().toList()
        );

        return new TokenResponse(
                accessToken,
                rawRefreshToken,
                AuthConstants.TOKEN_TYPE_BEARER,
                properties.getJwt().getAccessTokenExpirationSeconds(),
                savedSession.getSessionId()
        );
    }

    @Override
    @Transactional(noRollbackFor = RefreshTokenReuseException.class)
    public TokenResponse refreshTokens(String refreshToken, AuthRequestMetadata metadata) {
        Long sessionId = extractSessionIdFromRefreshToken(refreshToken);
        String oldTokenHash = AuthInputHelper.sha256Hex(refreshToken);
        String newRefreshToken = formatRefreshToken(sessionId, AuthInputHelper.generateSecureRandomToken(48));
        String newTokenHash = AuthInputHelper.sha256Hex(newRefreshToken);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime newExpiry = now.plusSeconds(properties.getJwt().getRefreshTokenExpirationSeconds());

        int updated = sessionRepository.rotateRefreshTokenAtomically(
                sessionId,
                oldTokenHash,
                newTokenHash,
                now,
                newExpiry
        );

        if (updated == 0) {
            UserSession existing = sessionRepository.findById(sessionId)
                    .orElseThrow(() -> new InvalidTokenException("Invalid refresh token"));

            if (existing.getRevokedAt() != null) {
                throw new InvalidTokenException("Session has been revoked");
            }
            if (existing.getExpiresAt() == null || !existing.getExpiresAt().isAfter(now)) {
                throw new TokenExpiredException("Refresh token has expired");
            }
            // Active session exists, not expired, not revoked, yet token hash mismatched -> token reuse / theft!
            log.warn("Refresh token reuse detected for userId={} sessionId={}", existing.getUser().getUserId(), sessionId);
            auditService.revokeCompromisedUserSessionsAndAudit(existing.getUser().getUserId(), sessionId, metadata);
            throw new RefreshTokenReuseException("Refresh token reuse detected; all active sessions have been revoked");
        }

        UserSession rotatedSession = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new InvalidTokenException("Session not found after rotation"));

        AuthUserSnapshot snapshot = userAuthIntegrationService.findByUserId(rotatedSession.getUser().getUserId())
                .orElseThrow(() -> new InvalidTokenException("User account no longer exists"));

        if (snapshot.accountStatus() != UserStatus.ACTIVE) {
            sessionRepository.revokeSessionByIdAndUserId(sessionId, snapshot.userId(), now);
            throw new AccountNotActiveException("Account is not active");
        }

        String accessToken = jwtTokenService.generateAccessToken(
                snapshot.userId(),
                snapshot.mobileNumber(),
                sessionId,
                snapshot.roles().stream().sorted().toList(),
                snapshot.permissions().stream().sorted().toList()
        );

        return new TokenResponse(
                accessToken,
                newRefreshToken,
                AuthConstants.TOKEN_TYPE_BEARER,
                properties.getJwt().getAccessTokenExpirationSeconds(),
                sessionId
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessionResponse> listActiveSessions(Long userId, Long currentSessionId, Pageable pageable) {
        int size = pageable != null ? Math.min(Math.max(1, pageable.getPageSize()), MAX_SESSIONS_PAGE_SIZE) : 20;
        int page = pageable != null ? Math.max(0, pageable.getPageNumber()) : 0;
        return sessionRepository
                .findByUser_UserIdAndRevokedAtIsNullAndExpiresAtAfterOrderByCreatedAtDesc(
                        userId,
                        LocalDateTime.now(),
                        PageRequest.of(page, size)
                )
                .stream()
                .map(s -> authMapper.toSessionResponse(s, currentSessionId))
                .toList();
    }

    @Override
    @Transactional
    public void revokeSession(Long userId, Long sessionId, AuthRequestMetadata metadata) {
        UserSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException("Session not found with id: " + sessionId));
        if (!session.getUser().getUserId().equals(userId)) {
            throw new AccessDeniedException("You do not have permission to revoke another user's session");
        }
        if (session.getRevokedAt() == null) {
            sessionRepository.revokeSessionByIdAndUserId(sessionId, userId, LocalDateTime.now());
            auditService.recordSecurityEvent(
                    userId,
                    SecurityActionType.LOGOUT,
                    "USER_SESSION",
                    sessionId,
                    "Session revoked by user",
                    SecurityActionStatus.SUCCESS,
                    metadata
            );
        }
    }

    @Override
    @Transactional
    public void revokeSessionByRefreshToken(Long userId, String refreshToken, AuthRequestMetadata metadata) {
        Long sessionId = extractSessionIdFromRefreshToken(refreshToken);
        UserSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new InvalidTokenException("Invalid refresh token"));
        if (userId != null && !session.getUser().getUserId().equals(userId)) {
            throw new AccessDeniedException("Refresh token does not belong to the authenticated user");
        }
        String tokenHash = AuthInputHelper.sha256Hex(refreshToken);
        if (!AuthInputHelper.constantTimeEquals(tokenHash, session.getSessionTokenHash())) {
            throw new InvalidTokenException("Invalid refresh token");
        }
        sessionRepository.revokeSessionByIdAndUserId(sessionId, session.getUser().getUserId(), LocalDateTime.now());
        auditService.recordSecurityEvent(
                session.getUser().getUserId(),
                SecurityActionType.LOGOUT,
                "USER_SESSION",
                sessionId,
                "User logged out of session",
                SecurityActionStatus.SUCCESS,
                metadata
        );
    }

    @Override
    @Transactional
    public void revokeAllSessions(Long userId, AuthRequestMetadata metadata) {
        int revokedCount = sessionRepository.revokeAllActiveSessionsForUser(userId, LocalDateTime.now());
        auditService.recordSecurityEvent(
                userId,
                SecurityActionType.LOGOUT,
                "USER_SESSION",
                userId,
                "Revoked all active sessions (count=" + revokedCount + ")",
                SecurityActionStatus.SUCCESS,
                metadata
        );
    }

    private void recordOrUpdateDevice(User user, AuthRequestMetadata metadata, LocalDateTime now) {
        if (metadata == null) {
            return;
        }
        String rawDeviceId = metadata.deviceIdentifier();
        if (rawDeviceId == null || rawDeviceId.isBlank()) {
            String fallback = (metadata.userAgent() != null ? metadata.userAgent() : "unknown")
                    + "|" + (metadata.deviceName() != null ? metadata.deviceName() : "default");
            rawDeviceId = fallback;
        }
        String deviceHash = AuthInputHelper.sha256Hex(rawDeviceId);

        UserDevice device = deviceRepository.findByUser_UserIdAndDeviceIdentifierHash(user.getUserId(), deviceHash)
                .orElseGet(() -> {
                    UserDevice d = new UserDevice();
                    d.setUser(user);
                    d.setDeviceIdentifierHash(deviceHash);
                    d.setFirstRegisteredAt(now);
                    d.setActive(true);
                    return d;
                });

        device.setDeviceName(AuthInputHelper.truncate(metadata.deviceName(), 150));
        device.setDeviceType(metadata.deviceType() != null ? metadata.deviceType() : DeviceType.OTHER);
        device.setOperatingSystem(AuthInputHelper.truncate(metadata.operatingSystem(), 100));
        device.setBrowserName(AuthInputHelper.truncate(metadata.browserName(), 100));
        device.setLastAccessedAt(now);
        deviceRepository.save(device);
    }

    private String formatRefreshToken(Long sessionId, String secret) {
        return sessionId + "." + secret;
    }

    private Long extractSessionIdFromRefreshToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new InvalidTokenException("Refresh token is required");
        }
        int dotIndex = refreshToken.indexOf('.');
        if (dotIndex <= 0 || dotIndex == refreshToken.length() - 1) {
            throw new InvalidTokenException("Malformed refresh token");
        }
        try {
            long sessionId = Long.parseLong(refreshToken.substring(0, dotIndex));
            if (sessionId <= 0) {
                throw new InvalidTokenException("Malformed refresh token");
            }
            return sessionId;
        } catch (NumberFormatException ex) {
            throw new InvalidTokenException("Malformed refresh token");
        }
    }
}
