package com.goldenlife.backend.modules.inventory.dto.request;

import com.goldenlife.backend.modules.inventory.enums.CapacityUnit;
import com.goldenlife.backend.modules.inventory.enums.LocationStatus;
import com.goldenlife.backend.modules.inventory.enums.LocationType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateWarehouseLocationRequest(
        Long parentLocationId,

        @NotBlank(message = "Location name is required")
        @Size(max = 120)
        String locationName,

        @NotNull(message = "Location type is required")
        LocationType locationType,

        @DecimalMin(value = "0.001", message = "Maximum capacity must be greater than zero")
        BigDecimal maximumCapacity,

        CapacityUnit capacityUnit,

        LocationStatus locationStatus
) {
}
