package com.goldenlife.backend.modules.user.dto.response;

import com.goldenlife.backend.modules.user.entity.UserStatus;
import java.util.Set;

/**
 * Internal authentication snapshot for cross-module auth integration.
 * Contains the stored password hash for credential verification inside the backend
 * and must NEVER be serialized or returned directly in REST API responses.
 */
public record AuthUserSnapshot(
        Long userId,
        String fullName,
        String email,
        String mobileNumber,
        String passwordHash,
        UserStatus accountStatus,
        boolean emailVerified,
        boolean mobileVerified,
        Set<String> roles,
        Set<String> permissions
) {
}
