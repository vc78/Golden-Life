package com.goldenlife.backend.modules.order.integration;

import java.math.BigDecimal;

/**
 * Integration contract with the Payment module. Order never executes gateway charges directly.
 */
public interface OrderPaymentIntegrationPort {

    PaymentInitiationResult initiatePayment(
            Long orderId,
            String orderNumber,
            Long userId,
            BigDecimal amount,
            String currencyCode,
            String idempotencyKey
    );

    boolean isOrderPaymentCaptured(Long orderId);

    RefundInitiationResult initiateRefund(
            Long orderId,
            Long refundId,
            String refundReference,
            BigDecimal refundAmount,
            String reason
    );

    record PaymentInitiationResult(boolean initiated, String paymentNumber, String message) {
    }

    record RefundInitiationResult(boolean accepted, String gatewayRefundId, String message) {
    }
}
