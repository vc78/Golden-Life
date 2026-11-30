package com.goldenlife.backend.modules.catalog.dto.response;

import java.math.BigDecimal;

public record ProductPriceResponse(
        BigDecimal mrp,
        BigDecimal sellingPrice,
        BigDecimal discountAmount,
        BigDecimal discountPercentage,
        BigDecimal effectivePrice,
        BigDecimal gstRate,
        BigDecimal estimatedTaxAmount,
        String appliedDiscountName
) {
}
