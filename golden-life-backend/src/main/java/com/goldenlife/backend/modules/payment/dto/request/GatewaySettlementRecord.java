package com.goldenlife.backend.modules.payment.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record GatewaySettlementRecord(
        @NotBlank(message = "Gateway transaction reference is required")
        String providerTransactionId,

        String providerOrderId,

        @NotNull(message = "Gateway amount is required")
        @DecimalMin(value = "0.00", message = "Gateway amount cannot be negative")
        BigDecimal amount,

        String currencyCode,

        LocalDateTime transactionDate
) {
}
