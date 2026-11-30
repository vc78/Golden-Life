package com.goldenlife.backend.modules.membership.dto.response;

import com.goldenlife.backend.modules.membership.enums.MembershipPaymentPurpose;
import com.goldenlife.backend.modules.membership.enums.MembershipPaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MembershipPaymentResponse(
        Long membershipPaymentId,
        Long membershipId,
        Long paymentId,
        String paymentNumber,
        Long orderId,
        String providerOrderId,
        String checkoutKeyId,
        MembershipPaymentPurpose paymentPurpose,
        BigDecimal amount,
        String currencyCode,
        MembershipPaymentStatus paymentStatus,
        LocalDateTime paidAt,
        LocalDateTime createdAt
) {
}
