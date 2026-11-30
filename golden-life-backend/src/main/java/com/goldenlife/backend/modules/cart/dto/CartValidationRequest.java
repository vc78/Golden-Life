package com.goldenlife.backend.modules.cart.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CartValidationRequest(
        @NotEmpty @Valid List<CartLineItemRequest> items,
        String couponCode,
        boolean hasMembership
) {
    public record CartLineItemRequest(
            @NotNull Long variantId,
            @Min(1) int quantity
    ) {}
}
