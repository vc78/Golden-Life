package com.goldenlife.backend.modules.auth.token;

import java.time.Instant;
import java.util.List;

public record JwtClaims(
        String tokenId,
        Long userId,
        String subjectIdentifier,
        Long sessionId,
        String tokenUse,
        String email,
        List<String> roles,
        List<String> permissions,
        Instant issuedAt,
        Instant expiresAt
) {
}
