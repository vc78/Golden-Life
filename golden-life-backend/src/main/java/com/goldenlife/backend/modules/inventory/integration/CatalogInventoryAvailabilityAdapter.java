package com.goldenlife.backend.modules.inventory.integration;

import com.goldenlife.backend.modules.catalog.integration.InventoryAvailabilityPort;
import com.goldenlife.backend.modules.inventory.service.InventoryStockService;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Exposes live multi-warehouse stock availability to the Catalog module.
 */
@Component
public class CatalogInventoryAvailabilityAdapter implements InventoryAvailabilityPort {

    private final InventoryStockService inventoryStockService;

    public CatalogInventoryAvailabilityAdapter(InventoryStockService inventoryStockService) {
        this.inventoryStockService = inventoryStockService;
    }

    @Override
    public boolean isVariantInStock(Long variantId, long requestedQuantity) {
        if (requestedQuantity <= 0) {
            return false;
        }
        return inventoryStockService.isVariantAvailable(variantId, BigDecimal.valueOf(requestedQuantity));
    }
}
