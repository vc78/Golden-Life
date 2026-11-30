package com.goldenlife.backend.modules.auth.otp;

import com.goldenlife.backend.modules.auth.enums.OtpPurpose;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

/**
 * Fallback gateway used until an SMS provider implementation is wired in infrastructure/messaging.
 * Never logs raw OTP values and never claims delivery succeeded.
 */
@Component
@ConditionalOnMissingBean(value = OtpDeliveryGateway.class, ignored = UnconfiguredOtpDeliveryGateway.class)
public class UnconfiguredOtpDeliveryGateway implements OtpDeliveryGateway {

    private static final Logger log = LoggerFactory.getLogger(UnconfiguredOtpDeliveryGateway.class);

    @Override
    public OtpDeliveryResult dispatchSmsOtp(String mobileNumber, String otp, OtpPurpose purpose) {
        log.warn("SMS provider not configured; OTP generated for purpose={} but external SMS delivery was not dispatched", purpose);
        return new OtpDeliveryResult(
                false,
                "PROVIDER_NOT_CONFIGURED",
                "OTP challenge created; external SMS delivery requires SMS provider integration"
        );
    }
}
