package com.goldenlife.backend.modules.order.integration;

import java.math.BigDecimal;
import java.util.List;

/**
 * Integration contract with the Inventory module for stock validation and order reservations.
 */
public interface OrderInventoryReservationPort {

    boolean hasSufficientStock(Long variantId, BigDecimal quantity);

    void reserveStockForOrder(Long orderId, String orderNumber, List<ReservationLine> lines);

    void releaseReservationsForOrder(Long orderId, String reason);

    record ReservationLine(Long variantId, BigDecimal quantity) {
    }
}
