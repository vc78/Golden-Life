package com.goldenlife.backend.modules.finance.dto;

import com.goldenlife.backend.modules.finance.enums.FinancialTransactionStatus;
import com.goldenlife.backend.modules.finance.enums.FinancialTransactionType;
import com.goldenlife.backend.modules.finance.enums.TransactionDirection;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FinancialTransactionResponse(
        Long financialTransactionId,
        String transactionReference,
        FinancialTransactionType transactionType,
        TransactionDirection transactionDirection,
        String referenceType,
        Long referenceId,
        BigDecimal transactionAmount,
        String currencyCode,
        FinancialTransactionStatus transactionStatus,
        LocalDateTime transactionDate,
        String transactionDescription
) {}
