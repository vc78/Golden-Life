package com.goldenlife.backend.modules.marketing.dto.response;

import com.goldenlife.backend.modules.marketing.enums.RedemptionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RedemptionResponse(
        Long redemptionId,
        Long couponCodeId,
        String couponCode,
        Long promotionId,
        String promotionName,
        Long orderId,
        BigDecimal discountAmount,
        RedemptionStatus redemptionStatus,
        String idempotencyKey,
        LocalDateTime redeemedAt,
        LocalDateTime reversedAt,
        LocalDateTime createdAt
) {}
