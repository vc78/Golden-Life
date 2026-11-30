package com.goldenlife.backend.modules.catalog.dto.request;

import com.goldenlife.backend.modules.catalog.enums.ReviewStatus;
import jakarta.validation.constraints.NotNull;

public record ProductReviewModerationRequest(
        @NotNull(message = "Review status is required")
        ReviewStatus status
) {
}
