package com.goldenlife.backend.modules.inventory.repository;

import com.goldenlife.backend.modules.inventory.entity.InventoryAlert;
import com.goldenlife.backend.modules.inventory.enums.AlertStatus;
import com.goldenlife.backend.modules.inventory.enums.AlertType;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InventoryAlertRepository extends JpaRepository<InventoryAlert, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a FROM InventoryAlert a
            JOIN FETCH a.warehouse w
            JOIN FETCH a.variant v
            LEFT JOIN FETCH a.location l
            LEFT JOIN FETCH a.batch b
            LEFT JOIN FETCH a.assignedTo u
            WHERE a.alertId = :alertId
            """)
    Optional<InventoryAlert> findWithLockByAlertId(@Param("alertId") Long alertId);

    boolean existsByWarehouse_WarehouseIdAndVariant_VariantIdAndAlertTypeAndAlertStatus(
            Long warehouseId,
            Long variantId,
            AlertType alertType,
            AlertStatus alertStatus
    );

    boolean existsByBatch_BatchIdAndAlertTypeAndAlertStatus(
            Long batchId,
            AlertType alertType,
            AlertStatus alertStatus
    );

    @Query(
            value = """
                    SELECT a FROM InventoryAlert a
                    JOIN FETCH a.warehouse w
                    JOIN FETCH a.variant v
                    LEFT JOIN FETCH a.location l
                    LEFT JOIN FETCH a.batch b
                    LEFT JOIN FETCH a.assignedTo u
                    WHERE (:warehouseId IS NULL OR w.warehouseId = :warehouseId)
                      AND (:alertType IS NULL OR a.alertType = :alertType)
                      AND (:alertStatus IS NULL OR a.alertStatus = :alertStatus)
                    """,
            countQuery = """
                    SELECT COUNT(a) FROM InventoryAlert a
                    JOIN a.warehouse w
                    WHERE (:warehouseId IS NULL OR w.warehouseId = :warehouseId)
                      AND (:alertType IS NULL OR a.alertType = :alertType)
                      AND (:alertStatus IS NULL OR a.alertStatus = :alertStatus)
                    """
    )
    Page<InventoryAlert> searchAlerts(
            @Param("warehouseId") Long warehouseId,
            @Param("alertType") AlertType alertType,
            @Param("alertStatus") AlertStatus alertStatus,
            Pageable pageable
    );
}
