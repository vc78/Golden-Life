package com.goldenlife.backend.modules.inventory.dto.response;

import com.goldenlife.backend.modules.inventory.enums.WarehouseStatus;
import com.goldenlife.backend.modules.inventory.enums.WarehouseType;

import java.time.LocalDateTime;

public record WarehouseResponse(
        Long warehouseId,
        String warehouseCode,
        String warehouseName,
        WarehouseType warehouseType,
        Long managerUserId,
        String managerName,
        String contactPerson,
        String contactPhone,
        String contactEmail,
        String addressLine1,
        String addressLine2,
        String city,
        String district,
        String state,
        String country,
        String postalCode,
        WarehouseStatus warehouseStatus,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
