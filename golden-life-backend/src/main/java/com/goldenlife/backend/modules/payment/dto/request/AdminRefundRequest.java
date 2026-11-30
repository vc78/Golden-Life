package com.goldenlife.backend.modules.payment.dto.request;

import com.goldenlife.backend.modules.payment.enums.PaymentRefundMethod;
import com.goldenlife.backend.modules.payment.enums.PaymentRefundReason;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AdminRefundRequest(
        @NotNull(message = "Refund amount is required")
        @DecimalMin(value = "0.01", message = "Refund amount must be positive")
        BigDecimal refundAmount,

        @NotNull(message = "Refund reason is required")
        PaymentRefundReason refundReason,

        PaymentRefundMethod refundMethod,

        Long orderRefundId,

        @Size(max = 1000, message = "Admin notes cannot exceed 1000 characters")
        String adminNotes
) {
}
