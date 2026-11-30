package com.goldenlife.backend.modules.inventory.dto.response;

import com.goldenlife.backend.modules.inventory.enums.TransferStatus;

import java.time.LocalDateTime;
import java.util.List;

public record StockTransferResponse(
        Long transferId,
        String transferReference,
        Long sourceWarehouseId,
        String sourceWarehouseCode,
        Long destinationWarehouseId,
        String destinationWarehouseCode,
        Long requestedByUserId,
        Long approvedByUserId,
        Long dispatchedByUserId,
        Long receivedByUserId,
        LocalDateTime transferDate,
        LocalDateTime expectedArrivalDate,
        LocalDateTime receivedAt,
        TransferStatus transferStatus,
        String transportReference,
        String notes,
        List<StockTransferItemResponse> items,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
