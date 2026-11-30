package com.goldenlife.backend.modules.inventory.service;

import com.goldenlife.backend.modules.inventory.dto.request.ReserveStockRequest;
import com.goldenlife.backend.modules.inventory.dto.response.InventoryPagedResponse;
import com.goldenlife.backend.modules.inventory.dto.response.InventoryReservationResponse;
import com.goldenlife.backend.modules.inventory.dto.response.InventoryTransactionResponse;
import com.goldenlife.backend.modules.inventory.enums.ReservationStatus;
import com.goldenlife.backend.modules.order.integration.OrderInventoryReservationPort;
import com.goldenlife.backend.modules.user.entity.User;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface InventoryReservationService {

    InventoryReservationResponse reserveStock(ReserveStockRequest request);

    List<InventoryReservationResponse> reserveStockForOrder(
            Long orderId,
            String orderNumber,
            List<OrderInventoryReservationPort.ReservationLine> lines
    );

    InventoryReservationResponse releaseReservation(Long reservationId, String reason);

    void releaseReservationsForOrder(Long orderId, String reason);

    List<InventoryTransactionResponse> confirmReservation(Long reservationId, User performedBy);

    List<InventoryTransactionResponse> confirmReservationsForOrder(Long orderId, User performedBy);

    int expireOverdueReservations();

    List<InventoryReservationResponse> getReservationsByOrder(Long orderId);

    InventoryPagedResponse<InventoryReservationResponse> searchReservations(
            Long orderId,
            Long warehouseId,
            ReservationStatus status,
            Pageable pageable
    );
}
