package com.goldenlife.backend.modules.inventory.repository;

import com.goldenlife.backend.modules.inventory.entity.Warehouse;
import com.goldenlife.backend.modules.inventory.enums.WarehouseStatus;
import com.goldenlife.backend.modules.inventory.enums.WarehouseType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

    boolean existsByWarehouseCodeIgnoreCase(String warehouseCode);

    boolean existsByWarehouseCodeIgnoreCaseAndWarehouseIdNot(String warehouseCode, Long warehouseId);

    Optional<Warehouse> findByWarehouseCodeIgnoreCase(String warehouseCode);

    boolean existsByWarehouseIdAndManagerUser_UserId(Long warehouseId, Long userId);

    @Query("""
            SELECT w FROM Warehouse w
            LEFT JOIN FETCH w.managerUser
            WHERE w.warehouseId = :warehouseId
            """)
    Optional<Warehouse> findWithManagerById(@Param("warehouseId") Long warehouseId);

    @Query("""
            SELECT w FROM Warehouse w
            WHERE (:status IS NULL OR w.warehouseStatus = :status)
              AND (:type IS NULL OR w.warehouseType = :type)
              AND (:city IS NULL OR LOWER(w.city) = LOWER(:city))
              AND (:state IS NULL OR LOWER(w.state) = LOWER(:state))
            """)
    Page<Warehouse> searchWarehouses(
            @Param("status") WarehouseStatus status,
            @Param("type") WarehouseType type,
            @Param("city") String city,
            @Param("state") String state,
            Pageable pageable
    );
}
