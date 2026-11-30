package com.goldenlife.backend.modules.marketing.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Request to validate a coupon before checkout.
 * Sent by the checkout flow; the backend computes and returns the authoritative discount.
 */
public record CouponValidationRequest(
        @NotBlank String couponCode,
        @NotNull Long userId,
        @NotNull @DecimalMin("0.01") BigDecimal orderAmount,
        List<Long> productIds,
        List<Long> categoryIds,
        boolean hasMembership
) {}
