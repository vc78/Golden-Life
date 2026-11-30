package com.goldenlife.backend.modules.catalog.dto.response;

import java.time.LocalDateTime;

public record CategoryResponse(
        Long categoryId,
        Long parentCategoryId,
        String parentCategoryName,
        String categoryName,
        String categorySlug,
        String categoryDescription,
        String categoryImageUrl,
        int displayOrder,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
