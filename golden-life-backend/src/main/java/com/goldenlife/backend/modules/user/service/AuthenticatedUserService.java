package com.goldenlife.backend.modules.user.service;

import com.goldenlife.backend.modules.user.entity.User;
import org.springframework.security.core.Authentication;

/**
 * Resolves the authenticated principal and enforces user module ownership and role checks.
 */
public interface AuthenticatedUserService {

    User requireAuthenticatedUser(Authentication authentication);

    User requireActiveAuthenticatedUser(Authentication authentication);

    void requireSelfOrAdmin(Authentication authentication, Long targetUserId);

    void requireAdminUserViewAccess(Authentication authentication);

    void requireAdminUserManageAccess(Authentication authentication);
}
