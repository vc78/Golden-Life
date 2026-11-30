package com.goldenlife.backend.modules.catalog.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductReviewRequest(

        Long variantId,

        @NotNull(message = "Rating is required")
        @Min(value = 1, message = "Rating must be between 1 and 5")
        @Max(value = 5, message = "Rating must be between 1 and 5")
        Integer rating,

        @Size(max = 200, message = "Review title cannot exceed 200 characters")
        String reviewTitle,

        @Size(max = 5000, message = "Review comment cannot exceed 5000 characters")
        String reviewComment
) {
}
