package com.goldenlife.backend.modules.inventory.integration;

import com.goldenlife.backend.modules.inventory.service.InventoryReservationService;
import com.goldenlife.backend.modules.inventory.service.InventoryStockService;
import com.goldenlife.backend.modules.order.integration.OrderInventoryReservationPort;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Connects Order lifecycle reservation and cancellation hooks to Inventory reservations.
 */
@Component
public class OrderInventoryReservationAdapter implements OrderInventoryReservationPort {

    private final InventoryStockService inventoryStockService;
    private final InventoryReservationService reservationService;

    public OrderInventoryReservationAdapter(
            InventoryStockService inventoryStockService,
            InventoryReservationService reservationService
    ) {
        this.inventoryStockService = inventoryStockService;
        this.reservationService = reservationService;
    }

    @Override
    public boolean hasSufficientStock(Long variantId, BigDecimal quantity) {
        return inventoryStockService.isVariantAvailable(variantId, quantity);
    }

    @Override
    public void reserveStockForOrder(Long orderId, String orderNumber, List<ReservationLine> lines) {
        reservationService.reserveStockForOrder(orderId, orderNumber, lines);
    }

    @Override
    public void releaseReservationsForOrder(Long orderId, String reason) {
        reservationService.releaseReservationsForOrder(orderId, reason);
    }
}
