package com.goldenlife.backend.modules.payment.gateway.dto;

import java.math.BigDecimal;

public record GatewayPaymentRequest(
        String paymentNumber,
        String orderNumber,
        BigDecimal amount,
        String currencyCode,
        String idempotencyKey
) {
}
