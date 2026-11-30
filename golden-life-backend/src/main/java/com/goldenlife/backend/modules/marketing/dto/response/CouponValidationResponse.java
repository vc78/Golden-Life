package com.goldenlife.backend.modules.marketing.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Returns the backend-authoritative discount calculation.
 * The frontend must use this value; it must not submit its own discount.
 */
public record CouponValidationResponse(
        boolean valid,
        String rejectionReason,
        String couponCode,
        Long promotionId,
        String promotionName,
        BigDecimal calculatedDiscountAmount,
        BigDecimal originalOrderAmount,
        BigDecimal effectiveOrderAmount
) {}
