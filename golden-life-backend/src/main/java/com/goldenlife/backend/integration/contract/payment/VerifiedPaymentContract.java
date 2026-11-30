package com.goldenlife.backend.integration.contract.payment;

import java.math.BigDecimal;

public interface VerifiedPaymentContract {
    record ConfirmedPayment(Long paymentId, Long orderId, BigDecimal amount, String currency,
            String providerReference) {
        public ConfirmedPayment {
            if (paymentId == null || paymentId <= 0)
                throw new IllegalArgumentException("paymentId is invalid");
            if (amount == null || amount.signum() <= 0)
                throw new IllegalArgumentException("amount is invalid");
        }
    }

    ConfirmedPayment confirmByVerifiedProviderResult(String providerReference, String webhookIdempotencyKey);
}
