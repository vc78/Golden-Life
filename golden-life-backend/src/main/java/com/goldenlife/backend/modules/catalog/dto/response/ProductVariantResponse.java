package com.goldenlife.backend.modules.catalog.dto.response;

import com.goldenlife.backend.modules.catalog.enums.UnitOfMeasure;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductVariantResponse(
        Long variantId,
        Long productId,
        String sku,
        String barcode,
        String variantName,
        BigDecimal packQuantity,
        UnitOfMeasure unitOfMeasure,
        ProductPriceResponse pricing,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
