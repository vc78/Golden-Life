package com.goldenlife.backend.modules.catalog.dto.request;

import com.goldenlife.backend.modules.catalog.enums.ProductStatus;
import jakarta.validation.constraints.NotNull;

public record ProductStatusUpdateRequest(
        @NotNull(message = "Product status is required")
        ProductStatus status
) {
}
