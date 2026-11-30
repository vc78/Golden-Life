package com.goldenlife.backend.modules.order.integration;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Integration contract for retrieving and finalizing a customer's active Cart.
 * Implemented by the Cart module once active.
 */
public interface OrderCartIntegrationPort {

    Optional<CartSnapshot> getActiveCartForUser(Long userId);

    void markCartConvertedToOrder(Long cartId, Long userId, Long orderId, String orderNumber);

    record CartSnapshot(
            Long cartId,
            Long userId,
            String couponCode,
            List<CartLine> items
    ) {
    }

    record CartLine(
            Long variantId,
            BigDecimal quantity,
            BigDecimal capturedUnitPrice
    ) {
    }
}
