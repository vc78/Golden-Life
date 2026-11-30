package com.goldenlife.backend.modules.membership.dto.response;

import com.goldenlife.backend.modules.membership.enums.KitStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record MembershipKitResponse(
        Long membershipKitId,
        String kitNumber,
        Long membershipId,
        KitStatus kitStatus,
        int totalItems,
        BigDecimal totalKitValue,
        String deliveryPartner,
        String trackingNumber,
        String deliveryNotes,
        LocalDateTime dispatchedAt,
        LocalDateTime deliveredAt,
        List<MembershipKitItemResponse> items
) {
}
