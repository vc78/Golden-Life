package com.goldenlife.backend.modules.catalog.dto.response;

import com.goldenlife.backend.modules.catalog.enums.ImageType;
import java.time.LocalDateTime;

public record ProductImageResponse(
        Long imageId,
        Long productId,
        Long variantId,
        String imageUrl,
        String imageAltText,
        ImageType imageType,
        int displayOrder,
        boolean primaryImage,
        LocalDateTime createdAt
) {
}
