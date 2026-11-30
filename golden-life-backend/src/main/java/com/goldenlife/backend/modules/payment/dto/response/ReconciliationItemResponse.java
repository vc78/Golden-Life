package com.goldenlife.backend.modules.payment.dto.response;

import com.goldenlife.backend.modules.payment.enums.ReconciliationItemType;
import com.goldenlife.backend.modules.payment.enums.ReconciliationMatchStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReconciliationItemResponse(
        Long reconciliationItemId,
        Long paymentId,
        Long transactionId,
        String gatewayTransactionReference,
        String gatewayOrderReference,
        ReconciliationItemType itemType,
        ReconciliationMatchStatus matchStatus,
        BigDecimal internalAmount,
        BigDecimal gatewayAmount,
        BigDecimal discrepancyAmount,
        String currencyCode,
        String investigationNotes,
        LocalDateTime createdAt
) {
}
