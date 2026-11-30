package com.goldenlife.backend.modules.marketing.dto.request;

import com.goldenlife.backend.modules.marketing.enums.PromotionStatus;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record UpdatePromotionRequest(
        @Size(max = 200) String promotionName,
        @Size(max = 2000) String promotionDescription,
        PromotionStatus promotionStatus,
        @DecimalMin("0.00") BigDecimal discountValue,
        @DecimalMin("0.00") BigDecimal maximumDiscountAmount,
        @DecimalMin("0.00") BigDecimal minimumOrderAmount,
        @Min(1) Integer usageLimit,
        @Min(1) Integer usageLimitPerCustomer,
        LocalDateTime startDate,
        LocalDateTime endDate
) {}
