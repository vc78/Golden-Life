package com.goldenlife.backend.modules.order.dto.request;

import com.goldenlife.backend.modules.order.enums.OrderType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateOrderRequest(
        @NotNull(message = "Shipping address ID is required")
        @Positive(message = "Shipping address ID must be positive")
        Long shippingAddressId,

        @Positive(message = "Billing address ID must be positive")
        Long billingAddressId,

        OrderType orderType,

        @Size(max = 80, message = "Coupon code cannot exceed 80 characters")
        String couponCode,

        @Size(max = 100, message = "Idempotency key cannot exceed 100 characters")
        String idempotencyKey,

        @Size(max = 1000, message = "Customer notes cannot exceed 1000 characters")
        String customerNotes,

        @Valid
        List<OrderLineRequest> items
) {
}
