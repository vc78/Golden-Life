package com.goldenlife.backend.modules.inventory.repository;

import com.goldenlife.backend.modules.inventory.entity.StockTransfer;
import com.goldenlife.backend.modules.inventory.enums.TransferStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface StockTransferRepository extends JpaRepository<StockTransfer, Long> {

    boolean existsByTransferReference(String transferReference);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT DISTINCT t FROM StockTransfer t
            JOIN FETCH t.sourceWarehouse sw
            JOIN FETCH t.destinationWarehouse dw
            JOIN FETCH t.requestedBy req
            LEFT JOIN FETCH t.approvedBy app
            LEFT JOIN FETCH t.dispatchedBy disp
            LEFT JOIN FETCH t.receivedBy rec
            LEFT JOIN FETCH t.items i
            LEFT JOIN FETCH i.variant v
            LEFT JOIN FETCH i.sourceBatch sb
            LEFT JOIN FETCH i.destinationBatch db
            WHERE t.transferId = :transferId
            """)
    Optional<StockTransfer> findWithLockAndItemsById(@Param("transferId") Long transferId);

    @Query(
            value = """
                    SELECT t FROM StockTransfer t
                    JOIN FETCH t.sourceWarehouse sw
                    JOIN FETCH t.destinationWarehouse dw
                    JOIN FETCH t.requestedBy req
                    WHERE (:sourceWarehouseId IS NULL OR sw.warehouseId = :sourceWarehouseId)
                      AND (:destinationWarehouseId IS NULL OR dw.warehouseId = :destinationWarehouseId)
                      AND (:status IS NULL OR t.transferStatus = :status)
                    """,
            countQuery = """
                    SELECT COUNT(t) FROM StockTransfer t
                    JOIN t.sourceWarehouse sw
                    JOIN t.destinationWarehouse dw
                    WHERE (:sourceWarehouseId IS NULL OR sw.warehouseId = :sourceWarehouseId)
                      AND (:destinationWarehouseId IS NULL OR dw.warehouseId = :destinationWarehouseId)
                      AND (:status IS NULL OR t.transferStatus = :status)
                    """
    )
    Page<StockTransfer> searchTransfers(
            @Param("sourceWarehouseId") Long sourceWarehouseId,
            @Param("destinationWarehouseId") Long destinationWarehouseId,
            @Param("status") TransferStatus status,
            Pageable pageable
    );
}
