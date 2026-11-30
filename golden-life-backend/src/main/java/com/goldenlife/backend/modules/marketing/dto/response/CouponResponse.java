package com.goldenlife.backend.modules.marketing.dto.response;

import com.goldenlife.backend.modules.marketing.enums.CouponStatus;

import java.time.LocalDateTime;

public record CouponResponse(
        Long couponCodeId,
        Long promotionId,
        String promotionName,
        String couponCode,
        String couponDescription,
        CouponStatus couponStatus,
        Integer usageLimit,
        Integer usageLimitPerCustomer,
        int totalRedemptionCount,
        LocalDateTime validFrom,
        LocalDateTime validUntil,
        boolean isSingleUse,
        Long createdByUserId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
