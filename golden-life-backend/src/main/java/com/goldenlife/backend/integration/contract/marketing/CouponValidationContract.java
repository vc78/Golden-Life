package com.goldenlife.backend.integration.contract.marketing;

import java.math.BigDecimal;

public interface CouponValidationContract {
    record CouponValidationRequest(Long customerId, Long couponId, BigDecimal subtotal, String currency) {
        public CouponValidationRequest {
            if (customerId == null || customerId <= 0)
                throw new IllegalArgumentException("customerId is invalid");
            if (couponId == null || couponId <= 0)
                throw new IllegalArgumentException("couponId is invalid");
            if (subtotal == null || subtotal.signum() < 0)
                throw new IllegalArgumentException("subtotal is invalid");
        }
    }

    record CouponValidationResult(boolean valid, BigDecimal discountAmount, String failureCode) {
    }

    CouponValidationResult validate(CouponValidationRequest request);
}
