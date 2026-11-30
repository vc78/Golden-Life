package com.goldenlife.backend.modules.security.service;

import com.goldenlife.backend.modules.user.entity.User;
import org.springframework.security.core.Authentication;

/**
 * Resolves the trusted server-side User identity from Spring Security's Authentication.
 */
public interface SecurityContextUserResolver {

    User requireAuthenticatedUser(Authentication authentication);

    User requireActiveAuthenticatedUser(Authentication authentication);
}
