package com.goldenlife.backend.modules.payment.dto.response;

import com.goldenlife.backend.modules.payment.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PaymentResponse(
        Long paymentId,
        String paymentNumber,
        Long orderId,
        String orderNumber,
        Long userId,
        Long paymentMethodId,
        String paymentProvider,
        PaymentStatus paymentStatus,
        String currencyCode,
        BigDecimal paymentAmount,
        String providerOrderId,
        String providerPaymentId,
        String checkoutKeyId,
        LocalDateTime initiatedAt,
        LocalDateTime authorizedAt,
        LocalDateTime capturedAt,
        LocalDateTime failedAt,
        String failureCode,
        String failureReason,
        List<PaymentTransactionResponse> transactions
) {
}
