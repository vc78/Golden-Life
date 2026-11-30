package com.goldenlife.backend.modules.marketing.eligibility;

import java.math.BigDecimal;
import java.util.List;

/**
 * Context provided to the eligibility engine for evaluating a coupon.
 * Assembled by the calling service from trusted server-side data.
 */
public record EligibilityContext(
        Long userId,
        BigDecimal orderAmount,
        List<Long> productIds,
        List<Long> categoryIds,
        boolean hasMembership,
        boolean isFirstOrder
) {}
