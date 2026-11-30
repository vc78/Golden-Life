package com.goldenlife.backend.modules.auth.google;

import java.time.Instant;

public record GoogleTokenClaims(
        String subject,
        String email,
        boolean emailVerified,
        String fullName,
        String issuer,
        String audience,
        Instant expiresAt
) {
}
