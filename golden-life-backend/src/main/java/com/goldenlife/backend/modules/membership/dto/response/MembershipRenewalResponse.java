package com.goldenlife.backend.modules.membership.dto.response;

import com.goldenlife.backend.modules.membership.enums.RenewalStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record MembershipRenewalResponse(
        Long renewalId,
        String renewalNumber,
        Long membershipId,
        Long paymentId,
        RenewalStatus renewalStatus,
        LocalDate previousExpiryDate,
        LocalDate newExpiryDate,
        BigDecimal renewalAmount,
        String currencyCode,
        LocalDateTime initiatedAt,
        LocalDateTime confirmedAt,
        String renewalNotes
) {
}
