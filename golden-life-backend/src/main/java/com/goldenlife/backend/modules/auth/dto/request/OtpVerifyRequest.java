package com.goldenlife.backend.modules.auth.dto.request;

import com.goldenlife.backend.modules.auth.enums.OtpPurpose;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record OtpVerifyRequest(

        @NotBlank(message = "Mobile number is required")
        @Pattern(
                regexp = "^[6-9][0-9]{9}$",
                message = "Enter a valid 10-digit Indian mobile number"
        )
        String mobileNumber,

        @NotBlank(message = "OTP is required")
        @Pattern(
                regexp = "^[0-9]{6}$",
                message = "OTP must be a 6-digit numeric code"
        )
        String otp,

        @NotNull(message = "OTP purpose is required")
        OtpPurpose purpose
) {
}
