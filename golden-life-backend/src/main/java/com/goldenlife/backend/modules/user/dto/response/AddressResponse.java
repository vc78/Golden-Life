package com.goldenlife.backend.modules.user.dto.response;

import com.goldenlife.backend.modules.user.enums.AddressType;
import java.time.LocalDateTime;

public record AddressResponse(
        Long addressId,
        Long customerId,
        AddressType addressType,
        String recipientName,
        String mobileNumber,
        String addressLine1,
        String addressLine2,
        String landmark,
        String city,
        String district,
        String state,
        String country,
        String postalCode,
        boolean defaultAddress,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
