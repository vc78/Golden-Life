package com.goldenlife.backend.modules.order.dto.response;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long orderItemId,
        Long variantId,
        String productNameSnapshot,
        String variantNameSnapshot,
        String skuSnapshot,
        BigDecimal quantity,
        BigDecimal fulfilledQuantity,
        BigDecimal cancelledQuantity,
        BigDecimal unitPrice,
        BigDecimal discountAmount,
        BigDecimal taxAmount,
        BigDecimal lineTotal
) {
}
