package com.goldenlife.backend.modules.auth.otp;

public record OtpDeliveryResult(
        boolean dispatched,
        String deliveryStatus,
        String message
) {
}
