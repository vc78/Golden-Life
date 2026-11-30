package com.goldenlife.backend.modules.auth.mapper;

import com.goldenlife.backend.modules.auth.dto.response.AuthenticatedUserResponse;
import com.goldenlife.backend.modules.auth.dto.response.SessionResponse;
import com.goldenlife.backend.modules.auth.entity.UserSession;
import com.goldenlife.backend.modules.auth.principal.GoldenLifeUserPrincipal;
import com.goldenlife.backend.modules.user.dto.response.AuthUserSnapshot;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AuthMapper {

    public AuthenticatedUserResponse toAuthenticatedUserResponse(AuthUserSnapshot snapshot, Long sessionId) {
        return new AuthenticatedUserResponse(
                snapshot.userId(),
                snapshot.fullName(),
                snapshot.email(),
                snapshot.mobileNumber(),
                snapshot.accountStatus(),
                snapshot.emailVerified(),
                snapshot.mobileVerified(),
                sessionId,
                snapshot.roles().stream().sorted().toList(),
                snapshot.permissions().stream().sorted().toList()
        );
    }

    public AuthenticatedUserResponse toAuthenticatedUserResponse(GoldenLifeUserPrincipal principal) {
        List<String> roles = principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5))
                .sorted()
                .toList();

        List<String> permissions = principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> !a.startsWith("ROLE_"))
                .sorted()
                .toList();

        return new AuthenticatedUserResponse(
                principal.getUserId(),
                principal.getFullName(),
                principal.getEmail(),
                principal.getMobileNumber(),
                principal.getAccountStatus(),
                principal.isEmailVerified(),
                principal.isMobileVerified(),
                principal.getSessionId(),
                roles,
                permissions
        );
    }

    public SessionResponse toSessionResponse(UserSession session, Long currentSessionId) {
        return new SessionResponse(
                session.getSessionId(),
                session.getDeviceName(),
                session.getIpAddress(),
                session.getUserAgent(),
                session.getCreatedAt(),
                session.getLastActivityAt(),
                session.getExpiresAt(),
                currentSessionId != null && currentSessionId.equals(session.getSessionId())
        );
    }
}
