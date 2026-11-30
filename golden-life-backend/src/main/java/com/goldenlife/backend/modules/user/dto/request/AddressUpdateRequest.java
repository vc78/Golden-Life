package com.goldenlife.backend.modules.user.dto.request;

import com.goldenlife.backend.modules.user.enums.AddressType;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AddressUpdateRequest(

        AddressType addressType,

        @Size(min = 1, max = 150, message = "Recipient name must be between 1 and 150 characters")
        String recipientName,

        @Pattern(
                regexp = "^[6-9][0-9]{9}$",
                message = "Enter a valid 10-digit Indian mobile number"
        )
        String mobileNumber,

        @Size(min = 1, max = 255, message = "Address line 1 must be between 1 and 255 characters")
        String addressLine1,

        @Size(max = 255, message = "Address line 2 cannot exceed 255 characters")
        String addressLine2,

        @Size(max = 150, message = "Landmark cannot exceed 150 characters")
        String landmark,

        @Size(min = 1, max = 100, message = "City must be between 1 and 100 characters")
        String city,

        @Size(max = 100, message = "District cannot exceed 100 characters")
        String district,

        @Size(min = 1, max = 100, message = "State must be between 1 and 100 characters")
        String state,

        @Size(min = 1, max = 100, message = "Country must be between 1 and 100 characters")
        String country,

        @Pattern(
                regexp = "^[1-9][0-9]{5}$",
                message = "Enter a valid 6-digit Indian postal code"
        )
        String postalCode,

        Boolean defaultAddress
) {
}
