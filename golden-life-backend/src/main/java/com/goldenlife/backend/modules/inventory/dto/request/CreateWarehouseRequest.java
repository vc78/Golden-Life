package com.goldenlife.backend.modules.inventory.dto.request;

import com.goldenlife.backend.modules.inventory.enums.WarehouseType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateWarehouseRequest(
        @NotBlank(message = "Warehouse code is required")
        @Size(max = 30, message = "Warehouse code must not exceed 30 characters")
        String warehouseCode,

        @NotBlank(message = "Warehouse name is required")
        @Size(max = 150, message = "Warehouse name must not exceed 150 characters")
        String warehouseName,

        WarehouseType warehouseType,

        Long managerUserId,

        @Size(max = 120)
        String contactPerson,

        @Size(max = 15)
        String contactPhone,

        @Email(message = "Invalid contact email format")
        @Size(max = 150)
        String contactEmail,

        @NotBlank(message = "Address line 1 is required")
        @Size(max = 255)
        String addressLine1,

        @Size(max = 255)
        String addressLine2,

        @NotBlank(message = "City is required")
        @Size(max = 100)
        String city,

        @Size(max = 100)
        String district,

        @NotBlank(message = "State is required")
        @Size(max = 100)
        String state,

        @Size(max = 100)
        String country,

        @Size(max = 10)
        String postalCode
) {
}
