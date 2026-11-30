package com.goldenlife.backend.modules.catalog.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(

        Long parentCategoryId,

        @NotBlank(message = "Category name is required")
        @Size(max = 150, message = "Category name cannot exceed 150 characters")
        String categoryName,

        @Size(max = 180, message = "Category slug cannot exceed 180 characters")
        String categorySlug,

        String categoryDescription,

        @Size(max = 500, message = "Category image URL cannot exceed 500 characters")
        String categoryImageUrl,

        Integer displayOrder,

        Boolean active
) {
}
