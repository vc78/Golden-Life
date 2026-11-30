package com.goldenlife.backend.modules.order.dto.response;

import com.goldenlife.backend.modules.order.enums.RefundMethod;
import com.goldenlife.backend.modules.order.enums.RefundReason;
import com.goldenlife.backend.modules.order.enums.RefundStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RefundResponse(
        Long refundId,
        String refundReference,
        Long orderId,
        Long returnId,
        Long cancellationId,
        BigDecimal refundAmount,
        RefundReason refundReason,
        RefundStatus refundStatus,
        RefundMethod refundMethod,
        String gatewayRefundId,
        LocalDateTime initiatedAt,
        LocalDateTime processedAt,
        String failureReason
) {
}
