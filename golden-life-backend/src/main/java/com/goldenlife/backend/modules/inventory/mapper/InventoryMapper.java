package com.goldenlife.backend.modules.inventory.mapper;

import com.goldenlife.backend.modules.inventory.dto.response.*;
import com.goldenlife.backend.modules.inventory.entity.*;
import org.springframework.stereotype.Component;

@Component
public class InventoryMapper {

    public WarehouseResponse toWarehouseResponse(Warehouse warehouse) {
        return new WarehouseResponse(
                warehouse.getWarehouseId(),
                warehouse.getWarehouseCode(),
                warehouse.getWarehouseName(),
                warehouse.getWarehouseType(),
                warehouse.getManagerUser() != null ? warehouse.getManagerUser().getUserId() : null,
                warehouse.getManagerUser() != null ? warehouse.getManagerUser().getFullName() : null,
                warehouse.getContactPerson(),
                warehouse.getContactPhone(),
                warehouse.getContactEmail(),
                warehouse.getAddressLine1(),
                warehouse.getAddressLine2(),
                warehouse.getCity(),
                warehouse.getDistrict(),
                warehouse.getState(),
                warehouse.getCountry(),
                warehouse.getPostalCode(),
                warehouse.getWarehouseStatus(),
                warehouse.getCreatedAt(),
                warehouse.getUpdatedAt()
        );
    }

    public WarehouseLocationResponse toLocationResponse(WarehouseLocation location) {
        return new WarehouseLocationResponse(
                location.getLocationId(),
                location.getWarehouse().getWarehouseId(),
                location.getWarehouse().getWarehouseCode(),
                location.getParentLocation() != null ? location.getParentLocation().getLocationId() : null,
                location.getParentLocation() != null ? location.getParentLocation().getLocationCode() : null,
                location.getLocationCode(),
                location.getLocationName(),
                location.getLocationType(),
                location.getMaximumCapacity(),
                location.getCapacityUnit(),
                location.getLocationStatus(),
                location.getCreatedAt(),
                location.getUpdatedAt()
        );
    }

    public InventoryStockResponse toStockResponse(InventoryStock stock) {
        return new InventoryStockResponse(
                stock.getInventoryStockId(),
                stock.getWarehouse().getWarehouseId(),
                stock.getWarehouse().getWarehouseCode(),
                stock.getWarehouse().getWarehouseName(),
                stock.getLocation() != null ? stock.getLocation().getLocationId() : null,
                stock.getLocation() != null ? stock.getLocation().getLocationCode() : null,
                stock.getVariant().getVariantId(),
                stock.getVariant().getSku(),
                stock.getVariant().getVariantName(),
                stock.getTotalQuantity(),
                stock.getReservedQuantity(),
                stock.getDamagedQuantity(),
                stock.computeAvailableQuantity(),
                stock.getLastStockUpdatedAt(),
                stock.getCreatedAt()
        );
    }

    public InventoryBatchResponse toBatchResponse(InventoryBatch batch) {
        return new InventoryBatchResponse(
                batch.getBatchId(),
                batch.getWarehouse().getWarehouseId(),
                batch.getWarehouse().getWarehouseCode(),
                batch.getLocation() != null ? batch.getLocation().getLocationId() : null,
                batch.getLocation() != null ? batch.getLocation().getLocationCode() : null,
                batch.getVariant().getVariantId(),
                batch.getVariant().getSku(),
                batch.getVariant().getVariantName(),
                batch.getSupplierId(),
                batch.getGoodsReceiptItemId(),
                batch.getBatchNumber(),
                batch.getManufacturingDate(),
                batch.getExpiryDate(),
                batch.getReceivedQuantity(),
                batch.getAvailableQuantity(),
                batch.getDamagedQuantity(),
                batch.getPurchaseCost(),
                batch.getBatchStatus(),
                batch.getCreatedAt(),
                batch.getUpdatedAt()
        );
    }

    public InventoryTransactionResponse toTransactionResponse(InventoryTransaction txn) {
        return new InventoryTransactionResponse(
                txn.getTransactionId(),
                txn.getTransactionReference(),
                txn.getWarehouse().getWarehouseId(),
                txn.getWarehouse().getWarehouseCode(),
                txn.getLocation() != null ? txn.getLocation().getLocationId() : null,
                txn.getLocation() != null ? txn.getLocation().getLocationCode() : null,
                txn.getVariant().getVariantId(),
                txn.getVariant().getSku(),
                txn.getBatch() != null ? txn.getBatch().getBatchId() : null,
                txn.getBatch() != null ? txn.getBatch().getBatchNumber() : null,
                txn.getTransactionType(),
                txn.getQuantity(),
                txn.getStockDirection(),
                txn.getReferenceType(),
                txn.getReferenceId(),
                txn.getUnitCost(),
                txn.getPerformedBy().getUserId(),
                txn.getPerformedBy().getFullName(),
                txn.getTransactionNotes(),
                txn.getCreatedAt()
        );
    }

    public InventoryReservationResponse toReservationResponse(InventoryReservation reservation) {
        return new InventoryReservationResponse(
                reservation.getReservationId(),
                reservation.getReservationReference(),
                reservation.getWarehouse().getWarehouseId(),
                reservation.getWarehouse().getWarehouseCode(),
                reservation.getLocation() != null ? reservation.getLocation().getLocationId() : null,
                reservation.getLocation() != null ? reservation.getLocation().getLocationCode() : null,
                reservation.getVariant().getVariantId(),
                reservation.getVariant().getSku(),
                reservation.getBatch() != null ? reservation.getBatch().getBatchId() : null,
                reservation.getBatch() != null ? reservation.getBatch().getBatchNumber() : null,
                reservation.getOrderId(),
                reservation.getReservedQuantity(),
                reservation.getReservationStatus(),
                reservation.getReservedAt(),
                reservation.getExpiresAt(),
                reservation.getReleasedAt(),
                reservation.getNotes(),
                reservation.getCreatedAt(),
                reservation.getUpdatedAt()
        );
    }

    public InventoryAdjustmentResponse toAdjustmentResponse(InventoryAdjustment adjustment) {
        return new InventoryAdjustmentResponse(
                adjustment.getAdjustmentId(),
                adjustment.getAdjustmentReference(),
                adjustment.getWarehouse().getWarehouseId(),
                adjustment.getWarehouse().getWarehouseCode(),
                adjustment.getVariant().getVariantId(),
                adjustment.getVariant().getSku(),
                adjustment.getBatch() != null ? adjustment.getBatch().getBatchId() : null,
                adjustment.getBatch() != null ? adjustment.getBatch().getBatchNumber() : null,
                adjustment.getAdjustmentType(),
                adjustment.getSystemQuantity(),
                adjustment.getPhysicalQuantity(),
                adjustment.getAdjustmentQuantity(),
                adjustment.getAdjustmentReason(),
                adjustment.getRequestedBy().getUserId(),
                adjustment.getRequestedBy().getFullName(),
                adjustment.getApprovedBy() != null ? adjustment.getApprovedBy().getUserId() : null,
                adjustment.getApprovedBy() != null ? adjustment.getApprovedBy().getFullName() : null,
                adjustment.getAdjustmentStatus(),
                adjustment.getApprovedAt(),
                adjustment.getCompletedAt(),
                adjustment.getCreatedAt(),
                adjustment.getUpdatedAt()
        );
    }

    public InventoryAlertResponse toAlertResponse(InventoryAlert alert) {
        return new InventoryAlertResponse(
                alert.getAlertId(),
                alert.getAlertReference(),
                alert.getWarehouse().getWarehouseId(),
                alert.getWarehouse().getWarehouseCode(),
                alert.getLocation() != null ? alert.getLocation().getLocationId() : null,
                alert.getVariant().getVariantId(),
                alert.getVariant().getSku(),
                alert.getBatch() != null ? alert.getBatch().getBatchId() : null,
                alert.getBatch() != null ? alert.getBatch().getBatchNumber() : null,
                alert.getAlertType(),
                alert.getAlertSeverity(),
                alert.getAlertMessage(),
                alert.getThresholdQuantity(),
                alert.getCurrentQuantity(),
                alert.getAlertStatus(),
                alert.getAssignedTo() != null ? alert.getAssignedTo().getUserId() : null,
                alert.getAssignedTo() != null ? alert.getAssignedTo().getFullName() : null,
                alert.getAcknowledgedAt(),
                alert.getResolvedAt(),
                alert.getCreatedAt(),
                alert.getUpdatedAt()
        );
    }

    public StockTransferItemResponse toTransferItemResponse(StockTransferItem item) {
        return new StockTransferItemResponse(
                item.getTransferItemId(),
                item.getVariant().getVariantId(),
                item.getVariant().getSku(),
                item.getVariant().getVariantName(),
                item.getSourceBatch() != null ? item.getSourceBatch().getBatchId() : null,
                item.getSourceBatch() != null ? item.getSourceBatch().getBatchNumber() : null,
                item.getDestinationBatch() != null ? item.getDestinationBatch().getBatchId() : null,
                item.getDestinationBatch() != null ? item.getDestinationBatch().getBatchNumber() : null,
                item.getRequestedQuantity(),
                item.getDispatchedQuantity(),
                item.getReceivedQuantity(),
                item.getDamagedQuantity(),
                item.getItemNotes()
        );
    }

    public StockTransferResponse toTransferResponse(StockTransfer transfer) {
        return new StockTransferResponse(
                transfer.getTransferId(),
                transfer.getTransferReference(),
                transfer.getSourceWarehouse().getWarehouseId(),
                transfer.getSourceWarehouse().getWarehouseCode(),
                transfer.getDestinationWarehouse().getWarehouseId(),
                transfer.getDestinationWarehouse().getWarehouseCode(),
                transfer.getRequestedBy().getUserId(),
                transfer.getApprovedBy() != null ? transfer.getApprovedBy().getUserId() : null,
                transfer.getDispatchedBy() != null ? transfer.getDispatchedBy().getUserId() : null,
                transfer.getReceivedBy() != null ? transfer.getReceivedBy().getUserId() : null,
                transfer.getTransferDate(),
                transfer.getExpectedArrivalDate(),
                transfer.getReceivedAt(),
                transfer.getTransferStatus(),
                transfer.getTransportReference(),
                transfer.getNotes(),
                transfer.getItems().stream().map(this::toTransferItemResponse).toList(),
                transfer.getCreatedAt(),
                transfer.getUpdatedAt()
        );
    }
}
