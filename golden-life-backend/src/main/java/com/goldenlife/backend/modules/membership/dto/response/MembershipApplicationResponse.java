package com.goldenlife.backend.modules.membership.dto.response;

import com.goldenlife.backend.modules.membership.enums.MembershipApplicationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MembershipApplicationResponse(
        Long applicationId,
        String applicationNumber,
        Long userId,
        Long planId,
        String planCode,
        String planName,
        BigDecimal planFee,
        String currencyCode,
        MembershipApplicationStatus applicationStatus,
        String applicantNotes,
        String rejectionReason,
        Long reviewedByUserId,
        LocalDateTime submittedAt,
        LocalDateTime reviewedAt,
        LocalDateTime completedAt,
        Long provisionedMembershipId
) {
}
