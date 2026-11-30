package com.goldenlife.backend.modules.membership.dto.request;

import jakarta.validation.constraints.Size;

public record MembershipKitRequest(
        @Size(max = 1000, message = "Delivery notes cannot exceed 1000 characters")
        String deliveryNotes
) {
}
