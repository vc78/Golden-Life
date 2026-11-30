package com.goldenlife.backend.modules.membership.integration;

/**
 * Optional SPI for external catalog-level membership-kit product eligibility flags.
 */
public interface MembershipKitEligibilityPort {

    boolean isVariantEligibleForMembershipKit(Long productId, Long variantId);
}
