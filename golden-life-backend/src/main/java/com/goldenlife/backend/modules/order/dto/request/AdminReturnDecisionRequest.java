package com.goldenlife.backend.modules.order.dto.request;

import jakarta.validation.constraints.Size;

public record AdminReturnDecisionRequest(
        @Size(max = 1000, message = "Admin notes cannot exceed 1000 characters")
        String adminNotes
) {
}
