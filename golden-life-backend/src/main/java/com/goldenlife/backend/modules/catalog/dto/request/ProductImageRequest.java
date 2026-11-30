package com.goldenlife.backend.modules.catalog.dto.request;

import com.goldenlife.backend.modules.catalog.enums.ImageType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductImageRequest(

        Long variantId,

        @NotBlank(message = "Image URL is required")
        @Size(max = 500, message = "Image URL cannot exceed 500 characters")
        String imageUrl,

        @Size(max = 255, message = "Alt text cannot exceed 255 characters")
        String imageAltText,

        ImageType imageType,

        Integer displayOrder,

        Boolean primaryImage
) {
}
