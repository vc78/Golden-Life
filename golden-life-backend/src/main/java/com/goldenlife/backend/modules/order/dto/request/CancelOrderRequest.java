package com.goldenlife.backend.modules.order.dto.request;

import com.goldenlife.backend.modules.order.enums.CancellationCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CancelOrderRequest(
        @NotBlank(message = "Cancellation reason is required")
        @Size(max = 500, message = "Cancellation reason cannot exceed 500 characters")
        String reason,

        CancellationCategory category,

        @Size(max = 1000, message = "Admin notes cannot exceed 1000 characters")
        String adminNotes
) {
}
