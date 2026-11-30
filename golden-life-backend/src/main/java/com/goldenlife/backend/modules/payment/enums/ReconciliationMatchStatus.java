package com.goldenlife.backend.modules.payment.enums;

public enum ReconciliationMatchStatus {
    MATCHED,
    AMOUNT_MISMATCH,
    MISSING_IN_GATEWAY,
    MISSING_IN_INTERNAL,
    REFERENCE_MISMATCH,
    DUPLICATE,
    UNDER_REVIEW
}
