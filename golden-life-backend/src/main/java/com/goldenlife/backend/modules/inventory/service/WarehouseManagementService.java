package com.goldenlife.backend.modules.inventory.service;

import com.goldenlife.backend.modules.inventory.dto.request.CreateWarehouseLocationRequest;
import com.goldenlife.backend.modules.inventory.dto.request.CreateWarehouseRequest;
import com.goldenlife.backend.modules.inventory.dto.request.UpdateWarehouseLocationRequest;
import com.goldenlife.backend.modules.inventory.dto.request.UpdateWarehouseRequest;
import com.goldenlife.backend.modules.inventory.dto.response.InventoryPagedResponse;
import com.goldenlife.backend.modules.inventory.dto.response.WarehouseLocationResponse;
import com.goldenlife.backend.modules.inventory.dto.response.WarehouseResponse;
import com.goldenlife.backend.modules.inventory.enums.LocationStatus;
import com.goldenlife.backend.modules.inventory.enums.WarehouseStatus;
import com.goldenlife.backend.modules.inventory.enums.WarehouseType;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface WarehouseManagementService {

    WarehouseResponse createWarehouse(CreateWarehouseRequest request);

    WarehouseResponse updateWarehouse(Long warehouseId, UpdateWarehouseRequest request);

    WarehouseResponse getWarehouse(Long warehouseId);

    InventoryPagedResponse<WarehouseResponse> searchWarehouses(
            WarehouseStatus status,
            WarehouseType type,
            String city,
            String state,
            Pageable pageable
    );

    void deleteWarehouse(Long warehouseId);

    WarehouseLocationResponse createLocation(Long warehouseId, CreateWarehouseLocationRequest request);

    WarehouseLocationResponse updateLocation(Long locationId, UpdateWarehouseLocationRequest request);

    List<WarehouseLocationResponse> listWarehouseLocations(Long warehouseId, LocationStatus status);

    void deleteLocation(Long locationId);
}
