package com.goldenlife.backend.modules.payment.dto.response;

import com.goldenlife.backend.modules.payment.enums.PaymentTransactionStatus;
import com.goldenlife.backend.modules.payment.enums.PaymentTransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentTransactionResponse(
        Long transactionId,
        String transactionReference,
        String providerTransactionId,
        PaymentTransactionType transactionType,
        PaymentTransactionStatus transactionStatus,
        BigDecimal transactionAmount,
        String currencyCode,
        String providerResponseCode,
        String providerResponseMessage,
        LocalDateTime transactionStartedAt,
        LocalDateTime transactionCompletedAt
) {
}
