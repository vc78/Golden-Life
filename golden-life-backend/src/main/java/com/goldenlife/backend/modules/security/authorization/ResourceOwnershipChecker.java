package com.goldenlife.backend.modules.security.authorization;

import com.goldenlife.backend.modules.security.enums.ResourceDomain;

/**
 * Reusable SPI implemented per business domain to verify server-side resource ownership
 * against actual database relationships.
 */
public interface ResourceOwnershipChecker {

    ResourceDomain supportedDomain();

    boolean isOwner(Long userId, Long resourceId);
}
