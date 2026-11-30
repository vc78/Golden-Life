package com.goldenlife.backend.modules.auth.dto.response;

import com.goldenlife.backend.modules.auth.enums.OtpPurpose;

public record OtpChallengeResponse(
        OtpPurpose purpose,
        String maskedDestination,
        long expiresInSeconds,
        long resendCooldownSeconds,
        boolean deliveryDispatched,
        String deliveryStatus,
        String message
) {
}
