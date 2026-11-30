package com.goldenlife.backend.modules.payment.dto.request;

import com.goldenlife.backend.modules.payment.enums.PaymentRefundMethod;
import com.goldenlife.backend.modules.payment.enums.PaymentRefundReason;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CustomerRefundRequest(
        @NotNull(message = "Payment ID is required")
        @Positive(message = "Payment ID must be positive")
        Long paymentId,

        @DecimalMin(value = "0.01", message = "Refund amount must be at least 0.01")
        BigDecimal refundAmount,

        @NotNull(message = "Refund reason is required")
        PaymentRefundReason refundReason,

        PaymentRefundMethod refundMethod,

        @NotBlank(message = "Customer reason is required")
        @Size(max = 1000, message = "Customer reason cannot exceed 1000 characters")
        String customerReason
) {
}
