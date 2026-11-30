package com.goldenlife.backend.modules.inventory.repository;

import com.goldenlife.backend.modules.inventory.entity.InventoryStock;
import com.goldenlife.backend.modules.inventory.enums.WarehouseStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface InventoryStockRepository extends JpaRepository<InventoryStock, Long> {

    boolean existsByWarehouse_WarehouseId(Long warehouseId);

    boolean existsByLocation_LocationId(Long locationId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT s FROM InventoryStock s
            WHERE s.warehouse.warehouseId = :warehouseId
              AND s.variant.variantId = :variantId
              AND s.location.locationId = :locationId
            """)
    Optional<InventoryStock> findWithLockByWarehouseVariantAndLocation(
            @Param("warehouseId") Long warehouseId,
            @Param("variantId") Long variantId,
            @Param("locationId") Long locationId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT s FROM InventoryStock s
            WHERE s.warehouse.warehouseId = :warehouseId
              AND s.variant.variantId = :variantId
              AND s.location IS NULL
            """)
    Optional<InventoryStock> findWithLockByWarehouseVariantWithoutLocation(
            @Param("warehouseId") Long warehouseId,
            @Param("variantId") Long variantId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT s FROM InventoryStock s
            JOIN s.warehouse w
            WHERE s.variant.variantId = :variantId
              AND w.warehouseStatus = com.goldenlife.backend.modules.inventory.enums.WarehouseStatus.ACTIVE
              AND (s.totalQuantity - s.reservedQuantity - s.damagedQuantity) > 0
            ORDER BY s.inventoryStockId ASC
            """)
    List<InventoryStock> findWithLockAvailableByVariantId(@Param("variantId") Long variantId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT s FROM InventoryStock s
            WHERE s.warehouse.warehouseId = :warehouseId
              AND s.variant.variantId = :variantId
            ORDER BY CASE WHEN s.location IS NULL THEN 0 ELSE 1 END, s.inventoryStockId ASC
            """)
    List<InventoryStock> findWithLockByWarehouseAndVariant(
            @Param("warehouseId") Long warehouseId,
            @Param("variantId") Long variantId
    );

    @Query("""
            SELECT COALESCE(SUM(s.totalQuantity - s.reservedQuantity - s.damagedQuantity), 0)
            FROM InventoryStock s
            JOIN s.warehouse w
            WHERE s.variant.variantId = :variantId
              AND w.warehouseStatus = :activeStatus
            """)
    BigDecimal sumAvailableQuantityByVariantId(
            @Param("variantId") Long variantId,
            @Param("activeStatus") WarehouseStatus activeStatus
    );

    @Query("""
            SELECT COALESCE(SUM(s.totalQuantity), 0)
            FROM InventoryStock s
            WHERE s.warehouse.warehouseId = :warehouseId
              AND s.variant.variantId = :variantId
            """)
    BigDecimal sumTotalQuantityByWarehouseAndVariant(
            @Param("warehouseId") Long warehouseId,
            @Param("variantId") Long variantId
    );

    @Query("""
            SELECT COALESCE(SUM(s.totalQuantity - s.reservedQuantity - s.damagedQuantity), 0)
            FROM InventoryStock s
            WHERE s.warehouse.warehouseId = :warehouseId
              AND s.variant.variantId = :variantId
            """)
    BigDecimal sumAvailableQuantityByWarehouseAndVariant(
            @Param("warehouseId") Long warehouseId,
            @Param("variantId") Long variantId
    );

    @Query(
            value = """
                    SELECT s FROM InventoryStock s
                    JOIN FETCH s.warehouse w
                    JOIN FETCH s.variant v
                    LEFT JOIN FETCH s.location l
                    WHERE (:warehouseId IS NULL OR w.warehouseId = :warehouseId)
                      AND (:variantId IS NULL OR v.variantId = :variantId)
                      AND (:sku IS NULL OR LOWER(v.sku) LIKE LOWER(CONCAT('%', :sku, '%')))
                      AND (:lowStockThreshold IS NULL OR (s.totalQuantity - s.reservedQuantity - s.damagedQuantity) <= :lowStockThreshold)
                    """,
            countQuery = """
                    SELECT COUNT(s) FROM InventoryStock s
                    JOIN s.warehouse w
                    JOIN s.variant v
                    WHERE (:warehouseId IS NULL OR w.warehouseId = :warehouseId)
                      AND (:variantId IS NULL OR v.variantId = :variantId)
                      AND (:sku IS NULL OR LOWER(v.sku) LIKE LOWER(CONCAT('%', :sku, '%')))
                      AND (:lowStockThreshold IS NULL OR (s.totalQuantity - s.reservedQuantity - s.damagedQuantity) <= :lowStockThreshold)
                    """
    )
    Page<InventoryStock> searchStock(
            @Param("warehouseId") Long warehouseId,
            @Param("variantId") Long variantId,
            @Param("sku") String sku,
            @Param("lowStockThreshold") BigDecimal lowStockThreshold,
            Pageable pageable
    );

    @Query("""
            SELECT s FROM InventoryStock s
            JOIN FETCH s.warehouse w
            JOIN FETCH s.variant v
            WHERE (:warehouseId IS NULL OR w.warehouseId = :warehouseId)
              AND (s.totalQuantity - s.reservedQuantity - s.damagedQuantity) <= :threshold
            ORDER BY (s.totalQuantity - s.reservedQuantity - s.damagedQuantity) ASC, s.inventoryStockId ASC
            """)
    List<InventoryStock> findLowStockRows(
            @Param("warehouseId") Long warehouseId,
            @Param("threshold") BigDecimal threshold
    );

    @Query("""
            SELECT s FROM InventoryStock s
            JOIN FETCH s.warehouse w
            JOIN FETCH s.variant v
            LEFT JOIN FETCH s.location l
            WHERE w.warehouseId = :warehouseId
            ORDER BY s.inventoryStockId ASC
            """)
    List<InventoryStock> findAllByWarehouseWithDetails(@Param("warehouseId") Long warehouseId);
}
