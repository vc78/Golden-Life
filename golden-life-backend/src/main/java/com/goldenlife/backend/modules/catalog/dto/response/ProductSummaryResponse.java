package com.goldenlife.backend.modules.catalog.dto.response;

import com.goldenlife.backend.modules.catalog.enums.ProductStatus;
import com.goldenlife.backend.modules.catalog.enums.ProductType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductSummaryResponse(
        Long productId,
        String productName,
        String productSlug,
        String productShortDescription,
        Long categoryId,
        String categoryName,
        Long brandId,
        String brandName,
        ProductType productType,
        ProductStatus productStatus,
        BigDecimal startingMrp,
        BigDecimal startingSellingPrice,
        String primaryImageUrl,
        LocalDateTime createdAt
) {
}
