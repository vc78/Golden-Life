package com.goldenlife.backend.modules.catalog.integration;

/**
 * SPI boundary for querying real-time stock availability from the Inventory module.
 */
public interface InventoryAvailabilityPort {

    boolean isVariantInStock(Long variantId, long requestedQuantity);
}
