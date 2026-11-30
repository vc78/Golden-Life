package com.goldenlife.backend.modules.order.dto.response;

import com.goldenlife.backend.modules.order.enums.OrderStatus;
import com.goldenlife.backend.modules.order.enums.OrderType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderSummaryResponse(
        Long orderId,
        String orderNumber,
        Long userId,
        OrderType orderType,
        OrderStatus orderStatus,
        String currencyCode,
        BigDecimal itemsSubtotal,
        BigDecimal discountTotal,
        BigDecimal taxTotal,
        BigDecimal shippingFee,
        BigDecimal handlingFee,
        BigDecimal grandTotal,
        LocalDateTime placedAt,
        LocalDateTime confirmedAt,
        LocalDateTime deliveredAt,
        LocalDateTime cancelledAt
) {
}
