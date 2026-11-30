package com.goldenlife.backend.modules.marketing.eligibility;

import java.math.BigDecimal;

/**
 * Result of the eligibility evaluation.
 * On success, contains the authoritative discount amount.
 */
public record EligibilityResult(
        boolean eligible,
        String rejectionReason,
        BigDecimal calculatedDiscountAmount
) {
    public static EligibilityResult approved(BigDecimal discountAmount) {
        return new EligibilityResult(true, null, discountAmount);
    }

    public static EligibilityResult rejected(String reason) {
        return new EligibilityResult(false, reason, BigDecimal.ZERO);
    }
}
