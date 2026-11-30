package com.goldenlife.backend.modules.user.service;

import com.goldenlife.backend.modules.user.dto.response.AuthUserSnapshot;
import com.goldenlife.backend.modules.user.dto.response.UserStatusResponse;

import java.util.Optional;

/**
 * Internal integration service used by the Authentication module to verify credentials,
 * resolve roles/permissions, and update verification flags.
 */
public interface UserAuthIntegrationService {

    Optional<AuthUserSnapshot> findByMobileNumber(String mobileNumber);

    Optional<AuthUserSnapshot> findByEmail(String email);

    Optional<AuthUserSnapshot> findByLoginIdentifier(String identifier);

    Optional<AuthUserSnapshot> findByUserId(Long userId);

    UserStatusResponse markMobileVerified(Long userId);

    UserStatusResponse markEmailVerified(Long userId);

    AuthUserSnapshot findOrCreateGoogleUser(String email, String fullName, boolean emailVerified);
}
