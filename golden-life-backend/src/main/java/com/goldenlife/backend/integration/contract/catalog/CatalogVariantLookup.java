package com.goldenlife.backend.integration.contract.catalog;

import java.math.BigDecimal;
import java.util.Optional;

public interface CatalogVariantLookup {
    record VariantSnapshot(Long variantId, Long productId, String sku, BigDecimal sellingPrice, String currencyCode) {
        public VariantSnapshot {
            if (variantId == null || variantId <= 0)
                throw new IllegalArgumentException("variantId is invalid");
            if (sellingPrice == null || sellingPrice.signum() < 0)
                throw new IllegalArgumentException("price is invalid");
        }
    }

    Optional<VariantSnapshot> findVariant(Long variantId);
}
