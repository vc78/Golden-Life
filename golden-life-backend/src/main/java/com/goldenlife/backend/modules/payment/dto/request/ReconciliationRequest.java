package com.goldenlife.backend.modules.payment.dto.request;

import com.goldenlife.backend.modules.payment.enums.ReconciliationType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public record ReconciliationRequest(
        @NotBlank(message = "Payment provider is required")
        String paymentProvider,

        ReconciliationType reconciliationType,

        @NotNull(message = "Period start is required")
        LocalDateTime periodStart,

        @NotNull(message = "Period end is required")
        LocalDateTime periodEnd,

        @Size(max = 2000, message = "Notes cannot exceed 2000 characters")
        String notes,

        @Valid
        List<GatewaySettlementRecord> gatewayRecords
) {
}
