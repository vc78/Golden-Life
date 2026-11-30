package com.goldenlife.backend.modules.cart.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartValidationResponse(
        boolean valid,
        List<CartLineItemResponse> items,
        BigDecimal subtotal,
        BigDecimal discountAmount,
        BigDecimal totalAmount,
        String appliedCouponCode,
        String couponMessage
) {
    public record CartLineItemResponse(
            Long variantId,
            Long productId,
            String sku,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal,
            boolean available
    ) {}
}
