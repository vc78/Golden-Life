package com.goldenlife.backend.modules.catalog.integration;

import com.goldenlife.backend.modules.catalog.enums.UnitOfMeasure;
import java.math.BigDecimal;

/**
 * Immutable catalog snapshot for Cart, Order, Inventory, and Membership modules.
 */
public record CatalogVariantSnapshot(
        Long productId,
        Long variantId,
        String productName,
        String variantName,
        String sku,
        BigDecimal packQuantity,
        UnitOfMeasure unitOfMeasure,
        BigDecimal mrp,
        BigDecimal sellingPrice,
        BigDecimal effectivePrice,
        BigDecimal gstRate,
        String hsnCode,
        boolean returnable,
        boolean availableForPurchase
) {
}
