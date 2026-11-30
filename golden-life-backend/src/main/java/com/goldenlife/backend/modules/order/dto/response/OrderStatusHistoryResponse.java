package com.goldenlife.backend.modules.order.dto.response;

import com.goldenlife.backend.modules.order.enums.OrderStatus;

import java.time.LocalDateTime;

public record OrderStatusHistoryResponse(
        Long historyId,
        OrderStatus previousStatus,
        OrderStatus newStatus,
        Long changedByUserId,
        String changeReason,
        LocalDateTime changedAt
) {
}
