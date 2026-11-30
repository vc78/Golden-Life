package com.goldenlife.backend.modules.membership.dto.response;

import com.goldenlife.backend.modules.membership.enums.MembershipStatus;

import java.time.LocalDateTime;

public record MembershipStatusHistoryResponse(
        Long statusHistoryId,
        MembershipStatus previousStatus,
        MembershipStatus newStatus,
        Long changedByUserId,
        String changeReason,
        LocalDateTime changedAt
) {
}
