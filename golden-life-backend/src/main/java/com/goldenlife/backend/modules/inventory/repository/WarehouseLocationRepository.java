package com.goldenlife.backend.modules.inventory.repository;

import com.goldenlife.backend.modules.inventory.entity.WarehouseLocation;
import com.goldenlife.backend.modules.inventory.enums.LocationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WarehouseLocationRepository extends JpaRepository<WarehouseLocation, Long> {

    boolean existsByWarehouse_WarehouseIdAndLocationCodeIgnoreCase(Long warehouseId, String locationCode);

    boolean existsByWarehouse_WarehouseIdAndLocationCodeIgnoreCaseAndLocationIdNot(
            Long warehouseId,
            String locationCode,
            Long locationId
    );

    boolean existsByParentLocation_LocationId(Long parentLocationId);

    List<WarehouseLocation> findByWarehouse_WarehouseIdOrderByLocationIdAsc(Long warehouseId);

    @Query("""
            SELECT l FROM WarehouseLocation l
            WHERE l.warehouse.warehouseId = :warehouseId
              AND (:status IS NULL OR l.locationStatus = :status)
            ORDER BY l.locationId ASC
            """)
    List<WarehouseLocation> findByWarehouseAndOptionalStatus(
            @Param("warehouseId") Long warehouseId,
            @Param("status") LocationStatus status
    );

    @Query("""
            SELECT l FROM WarehouseLocation l
            JOIN FETCH l.warehouse
            LEFT JOIN FETCH l.parentLocation
            WHERE l.locationId = :locationId
            """)
    Optional<WarehouseLocation> findWithDetailsById(@Param("locationId") Long locationId);
}
