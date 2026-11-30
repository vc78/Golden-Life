package com.goldenlife.backend.modules.marketing.dto.response;

import com.goldenlife.backend.modules.marketing.enums.PromotionApplicableTo;
import com.goldenlife.backend.modules.marketing.enums.PromotionStatus;
import com.goldenlife.backend.modules.marketing.enums.PromotionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PromotionResponse(
        Long promotionId,
        String promotionName,
        String promotionCode,
        String promotionDescription,
        PromotionType promotionType,
        BigDecimal discountValue,
        BigDecimal maximumDiscountAmount,
        BigDecimal minimumOrderAmount,
        PromotionStatus promotionStatus,
        PromotionApplicableTo applicableTo,
        Integer usageLimit,
        Integer usageLimitPerCustomer,
        int totalUsageCount,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Long createdByUserId,
        LocalDateTime approvedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
