package com.goldenlife.backend.modules.inventory.service.impl;

import com.goldenlife.backend.common.exception.DuplicateResourceException;
import com.goldenlife.backend.modules.inventory.dto.request.CreateWarehouseLocationRequest;
import com.goldenlife.backend.modules.inventory.dto.request.CreateWarehouseRequest;
import com.goldenlife.backend.modules.inventory.dto.request.UpdateWarehouseLocationRequest;
import com.goldenlife.backend.modules.inventory.dto.request.UpdateWarehouseRequest;
import com.goldenlife.backend.modules.inventory.dto.response.InventoryPagedResponse;
import com.goldenlife.backend.modules.inventory.dto.response.WarehouseLocationResponse;
import com.goldenlife.backend.modules.inventory.dto.response.WarehouseResponse;
import com.goldenlife.backend.modules.inventory.entity.Warehouse;
import com.goldenlife.backend.modules.inventory.entity.WarehouseLocation;
import com.goldenlife.backend.modules.inventory.enums.LocationStatus;
import com.goldenlife.backend.modules.inventory.enums.ReservationStatus;
import com.goldenlife.backend.modules.inventory.enums.WarehouseStatus;
import com.goldenlife.backend.modules.inventory.enums.WarehouseType;
import com.goldenlife.backend.modules.inventory.exception.InvalidStockMovementException;
import com.goldenlife.backend.modules.inventory.exception.WarehouseLocationNotFoundException;
import com.goldenlife.backend.modules.inventory.exception.WarehouseNotFoundException;
import com.goldenlife.backend.modules.inventory.mapper.InventoryMapper;
import com.goldenlife.backend.modules.inventory.repository.*;
import com.goldenlife.backend.modules.inventory.service.WarehouseManagementService;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WarehouseManagementServiceImpl implements WarehouseManagementService {

    private final WarehouseRepository warehouseRepository;
    private final WarehouseLocationRepository locationRepository;
    private final InventoryStockRepository stockRepository;
    private final InventoryBatchRepository batchRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final InventoryReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final InventoryMapper mapper;

    public WarehouseManagementServiceImpl(
            WarehouseRepository warehouseRepository,
            WarehouseLocationRepository locationRepository,
            InventoryStockRepository stockRepository,
            InventoryBatchRepository batchRepository,
            InventoryTransactionRepository transactionRepository,
            InventoryReservationRepository reservationRepository,
            UserRepository userRepository,
            InventoryMapper mapper
    ) {
        this.warehouseRepository = warehouseRepository;
        this.locationRepository = locationRepository;
        this.stockRepository = stockRepository;
        this.batchRepository = batchRepository;
        this.transactionRepository = transactionRepository;
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public WarehouseResponse createWarehouse(CreateWarehouseRequest request) {
        String normalizedCode = request.warehouseCode().trim().toUpperCase();
        if (warehouseRepository.existsByWarehouseCodeIgnoreCase(normalizedCode)) {
            throw new DuplicateResourceException("Warehouse code already exists: " + normalizedCode);
        }

        Warehouse warehouse = new Warehouse();
        warehouse.setWarehouseCode(normalizedCode);
        warehouse.setWarehouseName(request.warehouseName().trim());
        warehouse.setWarehouseType(request.warehouseType() != null ? request.warehouseType() : WarehouseType.CENTRAL);
        warehouse.setManagerUser(resolveManager(request.managerUserId()));
        warehouse.setContactPerson(trimOrNull(request.contactPerson()));
        warehouse.setContactPhone(trimOrNull(request.contactPhone()));
        warehouse.setContactEmail(trimOrNull(request.contactEmail()));
        warehouse.setAddressLine1(request.addressLine1().trim());
        warehouse.setAddressLine2(trimOrNull(request.addressLine2()));
        warehouse.setCity(request.city().trim());
        warehouse.setDistrict(trimOrNull(request.district()));
        warehouse.setState(request.state().trim());
        warehouse.setCountry(request.country() != null && !request.country().isBlank()
                ? request.country().trim()
                : "India");
        warehouse.setPostalCode(trimOrNull(request.postalCode()));
        warehouse.setWarehouseStatus(WarehouseStatus.ACTIVE);

        return mapper.toWarehouseResponse(warehouseRepository.save(warehouse));
    }

    @Override
    @Transactional
    public WarehouseResponse updateWarehouse(Long warehouseId, UpdateWarehouseRequest request) {
        Warehouse warehouse = warehouseRepository.findWithManagerById(warehouseId)
                .orElseThrow(() -> new WarehouseNotFoundException("Warehouse not found: " + warehouseId));

        if (request.warehouseStatus() != null && request.warehouseStatus() != WarehouseStatus.ACTIVE) {
            if (reservationRepository.existsByWarehouse_WarehouseIdAndReservationStatus(
                    warehouseId, ReservationStatus.ACTIVE)) {
                throw new InvalidStockMovementException(
                        "Cannot deactivate warehouse " + warehouse.getWarehouseCode()
                                + " while active stock reservations exist"
                );
            }
            warehouse.setWarehouseStatus(request.warehouseStatus());
        } else if (request.warehouseStatus() == WarehouseStatus.ACTIVE) {
            warehouse.setWarehouseStatus(WarehouseStatus.ACTIVE);
        }

        warehouse.setWarehouseName(request.warehouseName().trim());
        if (request.warehouseType() != null) {
            warehouse.setWarehouseType(request.warehouseType());
        }
        warehouse.setManagerUser(resolveManager(request.managerUserId()));
        warehouse.setContactPerson(trimOrNull(request.contactPerson()));
        warehouse.setContactPhone(trimOrNull(request.contactPhone()));
        warehouse.setContactEmail(trimOrNull(request.contactEmail()));
        warehouse.setAddressLine1(request.addressLine1().trim());
        warehouse.setAddressLine2(trimOrNull(request.addressLine2()));
        warehouse.setCity(request.city().trim());
        warehouse.setDistrict(trimOrNull(request.district()));
        warehouse.setState(request.state().trim());
        if (request.country() != null && !request.country().isBlank()) {
            warehouse.setCountry(request.country().trim());
        }
        warehouse.setPostalCode(trimOrNull(request.postalCode()));

        return mapper.toWarehouseResponse(warehouseRepository.save(warehouse));
    }

    @Override
    @Transactional(readOnly = true)
    public WarehouseResponse getWarehouse(Long warehouseId) {
        Warehouse warehouse = warehouseRepository.findWithManagerById(warehouseId)
                .orElseThrow(() -> new WarehouseNotFoundException("Warehouse not found: " + warehouseId));
        return mapper.toWarehouseResponse(warehouse);
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryPagedResponse<WarehouseResponse> searchWarehouses(
            WarehouseStatus status,
            WarehouseType type,
            String city,
            String state,
            Pageable pageable
    ) {
        Page<WarehouseResponse> page = warehouseRepository
                .searchWarehouses(status, type, trimOrNull(city), trimOrNull(state), pageable)
                .map(mapper::toWarehouseResponse);
        return InventoryPagedResponse.from(page);
    }

    @Override
    @Transactional
    public void deleteWarehouse(Long warehouseId) {
        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new WarehouseNotFoundException("Warehouse not found: " + warehouseId));

        if (stockRepository.existsByWarehouse_WarehouseId(warehouseId)
                || batchRepository.existsByWarehouse_WarehouseId(warehouseId)
                || transactionRepository.existsByWarehouse_WarehouseId(warehouseId)
                || reservationRepository.existsByWarehouse_WarehouseIdAndReservationStatus(
                        warehouseId, ReservationStatus.ACTIVE)) {
            throw new InvalidStockMovementException(
                    "Cannot delete warehouse " + warehouse.getWarehouseCode()
                            + " because it has stock, batches, active reservations, or ledger history"
            );
        }
        if (!locationRepository.findByWarehouse_WarehouseIdOrderByLocationIdAsc(warehouseId).isEmpty()) {
            throw new InvalidStockMovementException(
                    "Cannot delete warehouse " + warehouse.getWarehouseCode()
                            + " while storage locations exist; remove locations first"
            );
        }
        warehouseRepository.delete(warehouse);
    }

    @Override
    @Transactional
    public WarehouseLocationResponse createLocation(Long warehouseId, CreateWarehouseLocationRequest request) {
        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new WarehouseNotFoundException("Warehouse not found: " + warehouseId));

        String normalizedCode = request.locationCode().trim().toUpperCase();
        if (locationRepository.existsByWarehouse_WarehouseIdAndLocationCodeIgnoreCase(warehouseId, normalizedCode)) {
            throw new DuplicateResourceException(
                    "Location code " + normalizedCode + " already exists in warehouse " + warehouse.getWarehouseCode()
            );
        }

        WarehouseLocation parent = resolveParentLocation(warehouseId, null, request.parentLocationId());

        WarehouseLocation location = new WarehouseLocation();
        location.setWarehouse(warehouse);
        location.setParentLocation(parent);
        location.setLocationCode(normalizedCode);
        location.setLocationName(request.locationName().trim());
        location.setLocationType(request.locationType());
        location.setMaximumCapacity(request.maximumCapacity());
        location.setCapacityUnit(request.capacityUnit());
        location.setLocationStatus(LocationStatus.ACTIVE);

        return mapper.toLocationResponse(locationRepository.save(location));
    }

    @Override
    @Transactional
    public WarehouseLocationResponse updateLocation(Long locationId, UpdateWarehouseLocationRequest request) {
        WarehouseLocation location = locationRepository.findWithDetailsById(locationId)
                .orElseThrow(() -> new WarehouseLocationNotFoundException(
                        "Warehouse location not found: " + locationId
                ));

        WarehouseLocation parent = resolveParentLocation(
                location.getWarehouse().getWarehouseId(), locationId, request.parentLocationId());

        location.setParentLocation(parent);
        location.setLocationName(request.locationName().trim());
        location.setLocationType(request.locationType());
        location.setMaximumCapacity(request.maximumCapacity());
        location.setCapacityUnit(request.capacityUnit());
        if (request.locationStatus() != null) {
            location.setLocationStatus(request.locationStatus());
        }

        return mapper.toLocationResponse(locationRepository.save(location));
    }

    @Override
    @Transactional(readOnly = true)
    public List<WarehouseLocationResponse> listWarehouseLocations(Long warehouseId, LocationStatus status) {
        if (!warehouseRepository.existsById(warehouseId)) {
            throw new WarehouseNotFoundException("Warehouse not found: " + warehouseId);
        }
        return locationRepository.findByWarehouseAndOptionalStatus(warehouseId, status).stream()
                .map(mapper::toLocationResponse)
                .toList();
    }

    @Override
    @Transactional
    public void deleteLocation(Long locationId) {
        WarehouseLocation location = locationRepository.findById(locationId)
                .orElseThrow(() -> new WarehouseLocationNotFoundException(
                        "Warehouse location not found: " + locationId
                ));

        if (locationRepository.existsByParentLocation_LocationId(locationId)
                || stockRepository.existsByLocation_LocationId(locationId)
                || batchRepository.existsByLocation_LocationId(locationId)) {
            throw new InvalidStockMovementException(
                    "Cannot delete location " + location.getLocationCode()
                            + " while child locations, stock rows, or batches reference it"
            );
        }
        locationRepository.delete(location);
    }

    private WarehouseLocation resolveParentLocation(Long warehouseId, Long currentLocationId, Long parentLocationId) {
        if (parentLocationId == null) {
            return null;
        }
        if (currentLocationId != null && currentLocationId.equals(parentLocationId)) {
            throw new InvalidStockMovementException("Warehouse location cannot be its own parent");
        }
        WarehouseLocation parent = locationRepository.findWithDetailsById(parentLocationId)
                .orElseThrow(() -> new WarehouseLocationNotFoundException(
                        "Parent warehouse location not found: " + parentLocationId
                ));
        if (!parent.getWarehouse().getWarehouseId().equals(warehouseId)) {
            throw new InvalidStockMovementException("Parent location must belong to the same warehouse");
        }
        // Walk ancestors to prevent parent cycles when updating an existing hierarchy node
        WarehouseLocation cursor = parent.getParentLocation();
        while (cursor != null) {
            if (currentLocationId != null && currentLocationId.equals(cursor.getLocationId())) {
                throw new InvalidStockMovementException("Cyclic warehouse location hierarchy detected");
            }
            cursor = cursor.getParentLocation();
        }
        return parent;
    }

    private User resolveManager(Long managerUserId) {
        if (managerUserId == null) {
            return null;
        }
        return userRepository.findById(managerUserId)
                .orElseThrow(() -> new InvalidStockMovementException(
                        "Assigned warehouse manager user not found: " + managerUserId
                ));
    }

    private String trimOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
