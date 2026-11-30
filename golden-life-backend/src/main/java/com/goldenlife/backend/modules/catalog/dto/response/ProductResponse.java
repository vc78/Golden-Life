package com.goldenlife.backend.modules.catalog.dto.response;

import com.goldenlife.backend.modules.catalog.enums.ProductStatus;
import com.goldenlife.backend.modules.catalog.enums.ProductType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ProductResponse(
        Long productId,
        String productName,
        String productSlug,
        String productDescription,
        String productShortDescription,
        String manufacturerName,
        CategoryResponse category,
        BrandResponse brand,
        ProductType productType,
        BigDecimal gstRate,
        String hsnCode,
        String countryOfOrigin,
        boolean returnable,
        ProductStatus productStatus,
        List<ProductVariantResponse> variants,
        List<ProductImageResponse> images,
        List<ProductAttributeResponse> attributes,
        List<ProductTagResponse> tags,
        ProductRatingSummaryResponse ratingSummary,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
