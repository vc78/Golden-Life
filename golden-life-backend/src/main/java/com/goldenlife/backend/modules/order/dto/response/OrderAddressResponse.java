package com.goldenlife.backend.modules.order.dto.response;

import com.goldenlife.backend.modules.order.enums.OrderAddressType;

public record OrderAddressResponse(
        Long orderAddressId,
        OrderAddressType addressType,
        String recipientName,
        String recipientPhone,
        String addressLine1,
        String addressLine2,
        String landmark,
        String city,
        String district,
        String state,
        String postalCode,
        String country
) {
}
