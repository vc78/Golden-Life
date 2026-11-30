package com.goldenlife.backend.modules.marketing.dto.request;

import com.goldenlife.backend.modules.marketing.enums.PromotionApplicableTo;
import com.goldenlife.backend.modules.marketing.enums.PromotionType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreatePromotionRequest(
        @NotBlank @Size(max = 200) String promotionName,
        @NotBlank @Size(min = 3, max = 60) String promotionCode,
        @Size(max = 2000) String promotionDescription,
        @NotNull PromotionType promotionType,
        @NotNull @DecimalMin("0.00") BigDecimal discountValue,
        @DecimalMin("0.00") BigDecimal maximumDiscountAmount,
        @NotNull @DecimalMin("0.00") BigDecimal minimumOrderAmount,
        @NotNull PromotionApplicableTo applicableTo,
        @Min(1) Integer usageLimit,
        @Min(1) Integer usageLimitPerCustomer,
        @NotNull LocalDateTime startDate,
        @NotNull LocalDateTime endDate
) {}
