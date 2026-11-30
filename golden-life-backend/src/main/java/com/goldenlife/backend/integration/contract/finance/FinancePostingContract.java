package com.goldenlife.backend.integration.contract.finance;

import java.math.BigDecimal;

public interface FinancePostingContract {
    record PostingRequest(String idempotencyKey, String sourceModule, String sourceReference,
            String description, BigDecimal debitAmount, BigDecimal creditAmount, String currency) {
        public PostingRequest {
            if (idempotencyKey == null || idempotencyKey.isBlank())
                throw new IllegalArgumentException("idempotencyKey is required");
            if (sourceReference == null || sourceReference.isBlank())
                throw new IllegalArgumentException("sourceReference is required");
            if (debitAmount == null || creditAmount == null)
                throw new IllegalArgumentException("amount is required");
        }
    }

    record PostingResult(boolean posted, Long transactionId, boolean duplicate) {
    }

    PostingResult post(PostingRequest request);
}
