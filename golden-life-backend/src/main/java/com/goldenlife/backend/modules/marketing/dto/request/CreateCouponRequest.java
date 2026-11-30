package com.goldenlife.backend.modules.marketing.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record CreateCouponRequest(
        @NotNull Long promotionId,
        @NotBlank @Size(min = 3, max = 80) String couponCode,
        @Size(max = 500) String couponDescription,
        @Min(1) Integer usageLimit,
        @Min(1) Integer usageLimitPerCustomer,
        @NotNull LocalDateTime validFrom,
        @NotNull LocalDateTime validUntil,
        boolean isSingleUse
) {}
