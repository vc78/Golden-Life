package com.goldenlife.backend.modules.marketing.dto.request;

import com.goldenlife.backend.modules.marketing.enums.CouponStatus;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record UpdateCouponRequest(
        CouponStatus couponStatus,
        @Size(max = 500) String couponDescription,
        @Min(1) Integer usageLimit,
        @Min(1) Integer usageLimitPerCustomer,
        LocalDateTime validFrom,
        LocalDateTime validUntil
) {}
