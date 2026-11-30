package com.goldenlife.backend.modules.auth.otp;

import com.goldenlife.backend.modules.auth.enums.OtpPurpose;

/**
 * SPI for dispatching OTP codes over external SMS/notification channels.
 */
public interface OtpDeliveryGateway {

    OtpDeliveryResult dispatchSmsOtp(String mobileNumber, String otp, OtpPurpose purpose);
}
