package com.goldenlife.backend.modules.auth.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.goldenlife.backend.modules.auth.enums.OtpPurpose;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record OtpVerificationResponse(
        boolean verified,
        OtpPurpose purpose,
        String message,
        String resetToken,
        LoginResponse loginSession
) {
}
