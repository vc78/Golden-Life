package com.goldenlife.backend.modules.payment.dto.response;

import com.goldenlife.backend.modules.payment.enums.ReconciliationStatus;
import com.goldenlife.backend.modules.payment.enums.ReconciliationType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ReconciliationResponse(
        Long reconciliationId,
        String reconciliationNumber,
        String paymentProvider,
        ReconciliationType reconciliationType,
        ReconciliationStatus reconciliationStatus,
        LocalDateTime periodStart,
        LocalDateTime periodEnd,
        int totalGatewayTransactions,
        int totalInternalTransactions,
        BigDecimal gatewayTotalAmount,
        BigDecimal internalTotalAmount,
        BigDecimal discrepancyAmount,
        LocalDateTime startedAt,
        LocalDateTime completedAt,
        String reconciliationNotes,
        List<ReconciliationItemResponse> items
) {
}
