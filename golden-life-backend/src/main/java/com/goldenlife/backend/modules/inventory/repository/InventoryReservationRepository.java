package com.goldenlife.backend.modules.inventory.repository;

import com.goldenlife.backend.modules.inventory.entity.InventoryReservation;
import com.goldenlife.backend.modules.inventory.enums.ReservationStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface InventoryReservationRepository extends JpaRepository<InventoryReservation, Long> {

    boolean existsByOrderIdAndReservationStatus(Long orderId, ReservationStatus reservationStatus);

    boolean existsByWarehouse_WarehouseIdAndReservationStatus(Long warehouseId, ReservationStatus reservationStatus);

    List<InventoryReservation> findByOrderIdOrderByReservationIdAsc(Long orderId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT r FROM InventoryReservation r
            JOIN FETCH r.warehouse w
            JOIN FETCH r.variant v
            LEFT JOIN FETCH r.location l
            LEFT JOIN FETCH r.batch b
            WHERE r.reservationId = :reservationId
            """)
    Optional<InventoryReservation> findWithLockByReservationId(@Param("reservationId") Long reservationId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT r FROM InventoryReservation r
            JOIN FETCH r.warehouse w
            JOIN FETCH r.variant v
            LEFT JOIN FETCH r.location l
            LEFT JOIN FETCH r.batch b
            WHERE r.reservationReference = :reservationReference
            """)
    Optional<InventoryReservation> findWithLockByReservationReference(
            @Param("reservationReference") String reservationReference
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT r FROM InventoryReservation r
            JOIN FETCH r.warehouse w
            JOIN FETCH r.variant v
            LEFT JOIN FETCH r.location l
            LEFT JOIN FETCH r.batch b
            WHERE r.orderId = :orderId
              AND r.reservationStatus = :status
            ORDER BY r.reservationId ASC
            """)
    List<InventoryReservation> findWithLockByOrderIdAndStatus(
            @Param("orderId") Long orderId,
            @Param("status") ReservationStatus status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT r FROM InventoryReservation r
            JOIN FETCH r.warehouse w
            JOIN FETCH r.variant v
            LEFT JOIN FETCH r.location l
            WHERE r.reservationStatus = com.goldenlife.backend.modules.inventory.enums.ReservationStatus.ACTIVE
              AND r.expiresAt IS NOT NULL
              AND r.expiresAt <= :cutoff
            ORDER BY r.reservationId ASC
            """)
    List<InventoryReservation> findExpiredActiveReservations(@Param("cutoff") LocalDateTime cutoff);

    @Query(
            value = """
                    SELECT r FROM InventoryReservation r
                    JOIN FETCH r.warehouse w
                    JOIN FETCH r.variant v
                    LEFT JOIN FETCH r.location l
                    LEFT JOIN FETCH r.batch b
                    WHERE (:orderId IS NULL OR r.orderId = :orderId)
                      AND (:warehouseId IS NULL OR w.warehouseId = :warehouseId)
                      AND (:status IS NULL OR r.reservationStatus = :status)
                    """,
            countQuery = """
                    SELECT COUNT(r) FROM InventoryReservation r
                    JOIN r.warehouse w
                    WHERE (:orderId IS NULL OR r.orderId = :orderId)
                      AND (:warehouseId IS NULL OR w.warehouseId = :warehouseId)
                      AND (:status IS NULL OR r.reservationStatus = :status)
                    """
    )
    Page<InventoryReservation> searchReservations(
            @Param("orderId") Long orderId,
            @Param("warehouseId") Long warehouseId,
            @Param("status") ReservationStatus status,
            Pageable pageable
    );
}
