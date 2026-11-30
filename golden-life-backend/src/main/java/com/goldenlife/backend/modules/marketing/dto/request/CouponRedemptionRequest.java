package com.goldenlife.backend.modules.marketing.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Request to record a coupon redemption after payment is confirmed.
 */
public record CouponRedemptionRequest(
        @NotBlank String couponCode,
        @NotNull Long orderId,
        @NotNull @DecimalMin("0.00") BigDecimal orderAmount,
        List<Long> productIds,
        List<Long> categoryIds,
        boolean hasMembership,
        /** Caller-provided idempotency key to prevent double redemption. */
        @NotBlank String idempotencyKey
) {}
