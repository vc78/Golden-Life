package com.goldenlife.backend.modules.auth.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.goldenlife.backend.modules.auth.enums.OtpPurpose;

public record OtpChallengeResponse(
        OtpPurpose purpose,
        String maskedDestination,
        long expiresInSeconds,
        long resendCooldownSeconds,
        boolean deliveryDispatched,
        String deliveryStatus,
        String message,
        @JsonInclude(JsonInclude.Include.NON_NULL)
        String demoOtpCode
) {
    public OtpChallengeResponse(
            OtpPurpose purpose,
            String maskedDestination,
            long expiresInSeconds,
            long resendCooldownSeconds,
            boolean deliveryDispatched,
            String deliveryStatus,
            String message
    ) {
        this(purpose, maskedDestination, expiresInSeconds, resendCooldownSeconds,
                deliveryDispatched, deliveryStatus, message, null);
    }
}
