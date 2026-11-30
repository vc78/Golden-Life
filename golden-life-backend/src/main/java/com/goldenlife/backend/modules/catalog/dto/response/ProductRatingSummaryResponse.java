package com.goldenlife.backend.modules.catalog.dto.response;

import java.math.BigDecimal;

public record ProductRatingSummaryResponse(
        Long productId,
        BigDecimal averageRating,
        long approvedReviewCount
) {
}
