package com.goldenlife.backend.modules.inventory.dto.response;

import java.math.BigDecimal;

public record VariantAvailabilityResponse(
        Long variantId,
        BigDecimal totalAvailableQuantity,
        boolean inStock
) {
}
