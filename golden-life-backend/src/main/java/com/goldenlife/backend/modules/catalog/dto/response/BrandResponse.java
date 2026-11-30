package com.goldenlife.backend.modules.catalog.dto.response;

import java.time.LocalDateTime;

public record BrandResponse(
        Long brandId,
        String brandName,
        String brandSlug,
        String brandDescription,
        String brandLogoUrl,
        String websiteUrl,
        String countryOfOrigin,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
