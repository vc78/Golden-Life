package com.goldenlife.backend.modules.membership.dto.response;

import com.goldenlife.backend.modules.membership.enums.KitItemStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MembershipKitItemResponse(
        Long membershipKitItemId,
        Long variantId,
        String productNameSnapshot,
        String skuSnapshot,
        BigDecimal quantity,
        BigDecimal unitPrice,
        BigDecimal lineValue,
        KitItemStatus itemStatus,
        LocalDateTime createdAt
) {
}
