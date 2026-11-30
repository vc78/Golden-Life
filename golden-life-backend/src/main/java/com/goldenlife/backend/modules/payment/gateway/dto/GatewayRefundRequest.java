package com.goldenlife.backend.modules.payment.gateway.dto;

import java.math.BigDecimal;

public record GatewayRefundRequest(
        String providerPaymentId,
        String refundNumber,
        BigDecimal refundAmount,
        String currencyCode,
        String reason
) {
}
