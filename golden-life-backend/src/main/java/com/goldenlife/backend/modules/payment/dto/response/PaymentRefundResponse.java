package com.goldenlife.backend.modules.payment.dto.response;

import com.goldenlife.backend.modules.payment.enums.PaymentRefundMethod;
import com.goldenlife.backend.modules.payment.enums.PaymentRefundReason;
import com.goldenlife.backend.modules.payment.enums.PaymentRefundStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentRefundResponse(
        Long paymentRefundId,
        String refundNumber,
        Long paymentId,
        Long orderId,
        Long orderRefundId,
        PaymentRefundReason refundReason,
        PaymentRefundStatus refundStatus,
        BigDecimal refundAmount,
        String currencyCode,
        PaymentRefundMethod refundMethod,
        String gatewayRefundId,
        String customerReason,
        String adminNotes,
        LocalDateTime requestedAt,
        LocalDateTime reviewedAt,
        LocalDateTime processedAt
) {
}
