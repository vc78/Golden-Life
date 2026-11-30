package com.goldenlife.backend.modules.auth.service;

import com.goldenlife.backend.modules.auth.dto.response.SessionResponse;
import com.goldenlife.backend.modules.auth.dto.response.TokenResponse;
import com.goldenlife.backend.modules.auth.security.AuthRequestMetadata;
import com.goldenlife.backend.modules.user.dto.response.AuthUserSnapshot;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SessionService {

    TokenResponse createSessionAndIssueTokens(AuthUserSnapshot userSnapshot, AuthRequestMetadata metadata);

    TokenResponse refreshTokens(String refreshToken, AuthRequestMetadata metadata);

    List<SessionResponse> listActiveSessions(Long userId, Long currentSessionId, Pageable pageable);

    void revokeSession(Long userId, Long sessionId, AuthRequestMetadata metadata);

    void revokeSessionByRefreshToken(Long userId, String refreshToken, AuthRequestMetadata metadata);

    void revokeAllSessions(Long userId, AuthRequestMetadata metadata);
}
