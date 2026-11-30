package com.goldenlife.backend.modules.inventory.dto.response;

import com.goldenlife.backend.modules.inventory.enums.CapacityUnit;
import com.goldenlife.backend.modules.inventory.enums.LocationStatus;
import com.goldenlife.backend.modules.inventory.enums.LocationType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WarehouseLocationResponse(
        Long locationId,
        Long warehouseId,
        String warehouseCode,
        Long parentLocationId,
        String parentLocationCode,
        String locationCode,
        String locationName,
        LocationType locationType,
        BigDecimal maximumCapacity,
        CapacityUnit capacityUnit,
        LocationStatus locationStatus,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
