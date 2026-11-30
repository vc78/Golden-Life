package com.goldenlife.backend.modules.marketing.exception;

public class CouponValidationException extends RuntimeException {
    private final String reason;

    public CouponValidationException(String reason) {
        super(reason);
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }
}
