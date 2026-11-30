package com.goldenlife.backend.modules.order.dto.request;

import com.goldenlife.backend.modules.order.enums.OrderStatus;
import com.goldenlife.backend.modules.order.enums.OrderType;

import java.time.LocalDateTime;

public record OrderSearchRequest(
        Long userId,
        String orderNumber,
        OrderStatus status,
        OrderType orderType,
        LocalDateTime createdFrom,
        LocalDateTime createdTo
) {
}
