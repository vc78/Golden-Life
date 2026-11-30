package com.goldenlife.backend.modules.catalog.dto.request;

import com.goldenlife.backend.modules.catalog.enums.ProductStatus;
import com.goldenlife.backend.modules.catalog.enums.ProductType;
import java.math.BigDecimal;

public record ProductSearchRequest(
        String query,
        Long categoryId,
        Long brandId,
        ProductType productType,
        ProductStatus productStatus,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        Double minRating,
        String tagSlug,
        String attributeCode,
        String attributeValue
) {
}
