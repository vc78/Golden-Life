package com.goldenlife.backend.modules.finance.dto;

import com.goldenlife.backend.modules.finance.enums.FinancialTransactionType;
import com.goldenlife.backend.modules.finance.enums.TransactionDirection;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PostFinancialTransactionRequest(
        @NotBlank String transactionReference,
        @NotNull FinancialTransactionType transactionType,
        @NotNull TransactionDirection transactionDirection,
        String referenceType,
        Long referenceId,
        @NotNull @DecimalMin("0.01") BigDecimal transactionAmount,
        String currencyCode,
        String paymentMethod,
        String externalTransactionReference,
        String transactionDescription
) {}
