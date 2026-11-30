package com.goldenlife.backend.modules.catalog.dto.response;

import com.goldenlife.backend.modules.catalog.enums.ReviewStatus;
import java.time.LocalDateTime;

public record ProductReviewResponse(
        Long reviewId,
        Long productId,
        Long variantId,
        Long customerId,
        int rating,
        String reviewTitle,
        String reviewComment,
        boolean verifiedPurchase,
        ReviewStatus reviewStatus,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
