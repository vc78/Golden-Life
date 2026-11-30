package com.goldenlife.backend.modules.inventory.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.inventory.constants.InventoryConstants;
import com.goldenlife.backend.modules.inventory.dto.request.*;
import com.goldenlife.backend.modules.inventory.dto.response.*;
import com.goldenlife.backend.modules.inventory.enums.*;
import com.goldenlife.backend.modules.inventory.service.*;
import com.goldenlife.backend.modules.security.service.AuthorizationEvaluationService;
import com.goldenlife.backend.modules.security.service.SecurityContextUserResolver;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','INVENTORY_MANAGER') or hasAnyAuthority('INVENTORY_VIEW','INVENTORY_UPDATE','INVENTORY_ADJUST')")
public class InventoryController {

    private final WarehouseManagementService warehouseService;
    private final InventoryStockService stockService;
    private final InventoryReservationService reservationService;
    private final InventoryAdjustmentService adjustmentService;
    private final StockTransferService transferService;
    private final InventoryAlertService alertService;
    private final InventoryReportingService reportingService;
    private final AuthorizationEvaluationService authorizationService;
    private final SecurityContextUserResolver userResolver;

    public InventoryController(
            WarehouseManagementService warehouseService,
            InventoryStockService stockService,
            InventoryReservationService reservationService,
            InventoryAdjustmentService adjustmentService,
            StockTransferService transferService,
            InventoryAlertService alertService,
            InventoryReportingService reportingService,
            AuthorizationEvaluationService authorizationService,
            SecurityContextUserResolver userResolver
    ) {
        this.warehouseService = warehouseService;
        this.stockService = stockService;
        this.reservationService = reservationService;
        this.adjustmentService = adjustmentService;
        this.transferService = transferService;
        this.alertService = alertService;
        this.reportingService = reportingService;
        this.authorizationService = authorizationService;
        this.userResolver = userResolver;
    }

    // ==================== Warehouses & Storage Locations ====================

    @PostMapping("/warehouses")
    public ResponseEntity<ApiResponse<WarehouseResponse>> createWarehouse(
            Authentication authentication,
            @Valid @RequestBody CreateWarehouseRequest request
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_UPDATE);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Warehouse created", warehouseService.createWarehouse(request)));
    }

    @PutMapping("/warehouses/{warehouseId}")
    public ResponseEntity<ApiResponse<WarehouseResponse>> updateWarehouse(
            Authentication authentication,
            @PathVariable Long warehouseId,
            @Valid @RequestBody UpdateWarehouseRequest request
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_UPDATE);
        return ResponseEntity.ok(ApiResponse.success(
                "Warehouse updated",
                warehouseService.updateWarehouse(warehouseId, request)
        ));
    }

    @GetMapping("/warehouses/{warehouseId}")
    public ResponseEntity<ApiResponse<WarehouseResponse>> getWarehouse(
            Authentication authentication,
            @PathVariable Long warehouseId
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_VIEW);
        return ResponseEntity.ok(ApiResponse.success(warehouseService.getWarehouse(warehouseId)));
    }

    @GetMapping("/warehouses")
    public ResponseEntity<ApiResponse<InventoryPagedResponse<WarehouseResponse>>> searchWarehouses(
            Authentication authentication,
            @RequestParam(required = false) WarehouseStatus status,
            @RequestParam(required = false) WarehouseType type,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String state,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_VIEW);
        Pageable pageable = buildPageable(page, size, Sort.by(Sort.Direction.ASC, "warehouseId"));
        return ResponseEntity.ok(ApiResponse.success(
                warehouseService.searchWarehouses(status, type, city, state, pageable)
        ));
    }

    @DeleteMapping("/warehouses/{warehouseId}")
    public ResponseEntity<ApiResponse<Void>> deleteWarehouse(
            Authentication authentication,
            @PathVariable Long warehouseId
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_ADJUST);
        warehouseService.deleteWarehouse(warehouseId);
        return ResponseEntity.ok(ApiResponse.success("Warehouse deleted", null));
    }

    @PostMapping("/warehouses/{warehouseId}/locations")
    public ResponseEntity<ApiResponse<WarehouseLocationResponse>> createLocation(
            Authentication authentication,
            @PathVariable Long warehouseId,
            @Valid @RequestBody CreateWarehouseLocationRequest request
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_UPDATE);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Warehouse location created",
                        warehouseService.createLocation(warehouseId, request)
                ));
    }

    @GetMapping("/warehouses/{warehouseId}/locations")
    public ResponseEntity<ApiResponse<List<WarehouseLocationResponse>>> listWarehouseLocations(
            Authentication authentication,
            @PathVariable Long warehouseId,
            @RequestParam(required = false) LocationStatus status
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_VIEW);
        return ResponseEntity.ok(ApiResponse.success(
                warehouseService.listWarehouseLocations(warehouseId, status)
        ));
    }

    @PutMapping("/locations/{locationId}")
    public ResponseEntity<ApiResponse<WarehouseLocationResponse>> updateLocation(
            Authentication authentication,
            @PathVariable Long locationId,
            @Valid @RequestBody UpdateWarehouseLocationRequest request
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_UPDATE);
        return ResponseEntity.ok(ApiResponse.success(
                "Warehouse location updated",
                warehouseService.updateLocation(locationId, request)
        ));
    }

    @DeleteMapping("/locations/{locationId}")
    public ResponseEntity<ApiResponse<Void>> deleteLocation(
            Authentication authentication,
            @PathVariable Long locationId
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_ADJUST);
        warehouseService.deleteLocation(locationId);
        return ResponseEntity.ok(ApiResponse.success("Warehouse location deleted", null));
    }

    // ==================== Stock Movements & Batches ====================

    @PostMapping("/stock/receipts")
    public ResponseEntity<ApiResponse<InventoryStockResponse>> recordInboundReceipt(
            Authentication authentication,
            @Valid @RequestBody StockReceiptRequest request
    ) {
        User actor = requirePermissionAndActor(authentication, InventoryConstants.PERMISSION_INVENTORY_UPDATE);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                "Inbound stock receipt recorded",
                stockService.recordInboundReceipt(request, actor)
        ));
    }

    @PostMapping("/stock/issues")
    public ResponseEntity<ApiResponse<List<InventoryTransactionResponse>>> recordOutboundIssue(
            Authentication authentication,
            @Valid @RequestBody StockIssueRequest request
    ) {
        User actor = requirePermissionAndActor(authentication, InventoryConstants.PERMISSION_INVENTORY_UPDATE);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                "Outbound stock issue recorded",
                stockService.recordOutboundIssue(request, actor)
        ));
    }

    @GetMapping("/stock/{inventoryStockId}")
    public ResponseEntity<ApiResponse<InventoryStockResponse>> getStockById(
            Authentication authentication,
            @PathVariable Long inventoryStockId
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_VIEW);
        return ResponseEntity.ok(ApiResponse.success(stockService.getStockById(inventoryStockId)));
    }

    @GetMapping("/stock")
    public ResponseEntity<ApiResponse<InventoryPagedResponse<InventoryStockResponse>>> searchStock(
            Authentication authentication,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long variantId,
            @RequestParam(required = false) String sku,
            @RequestParam(required = false) BigDecimal lowStockThreshold,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_VIEW);
        Pageable pageable = buildPageable(page, size, Sort.by(Sort.Direction.ASC, "inventoryStockId"));
        return ResponseEntity.ok(ApiResponse.success(
                stockService.searchStock(warehouseId, variantId, sku, lowStockThreshold, pageable)
        ));
    }

    @GetMapping("/variants/{variantId}/availability")
    public ResponseEntity<ApiResponse<VariantAvailabilityResponse>> getVariantAvailability(
            Authentication authentication,
            @PathVariable Long variantId
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_VIEW);
        return ResponseEntity.ok(ApiResponse.success(stockService.getVariantAvailability(variantId)));
    }

    @GetMapping("/batches")
    public ResponseEntity<ApiResponse<InventoryPagedResponse<InventoryBatchResponse>>> searchBatches(
            Authentication authentication,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long variantId,
            @RequestParam(required = false) BatchStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_VIEW);
        Pageable pageable = buildPageable(page, size, Sort.unsorted());
        return ResponseEntity.ok(ApiResponse.success(
                stockService.searchBatches(warehouseId, variantId, status, pageable)
        ));
    }

    @PatchMapping("/batches/{batchId}/status")
    public ResponseEntity<ApiResponse<InventoryBatchResponse>> updateBatchStatus(
            Authentication authentication,
            @PathVariable Long batchId,
            @Valid @RequestBody UpdateBatchStatusRequest request
    ) {
        User actor = requirePermissionAndActor(authentication, InventoryConstants.PERMISSION_INVENTORY_ADJUST);
        return ResponseEntity.ok(ApiResponse.success(
                "Batch status updated",
                stockService.updateBatchStatus(batchId, request, actor)
        ));
    }

    // ==================== Stock Reservations ====================

    @PostMapping("/reservations")
    public ResponseEntity<ApiResponse<InventoryReservationResponse>> reserveStock(
            Authentication authentication,
            @Valid @RequestBody ReserveStockRequest request
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_UPDATE);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                "Stock reserved",
                reservationService.reserveStock(request)
        ));
    }

    @PostMapping("/reservations/{reservationId}/release")
    public ResponseEntity<ApiResponse<InventoryReservationResponse>> releaseReservation(
            Authentication authentication,
            @PathVariable Long reservationId,
            @Valid @RequestBody(required = false) ReleaseReservationRequest request
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_UPDATE);
        String reason = request != null ? request.reason() : null;
        return ResponseEntity.ok(ApiResponse.success(
                "Reservation released",
                reservationService.releaseReservation(reservationId, reason)
        ));
    }

    @PostMapping("/reservations/{reservationId}/confirm")
    public ResponseEntity<ApiResponse<List<InventoryTransactionResponse>>> confirmReservation(
            Authentication authentication,
            @PathVariable Long reservationId
    ) {
        User actor = requirePermissionAndActor(authentication, InventoryConstants.PERMISSION_INVENTORY_UPDATE);
        return ResponseEntity.ok(ApiResponse.success(
                "Reservation confirmed and deducted from stock",
                reservationService.confirmReservation(reservationId, actor)
        ));
    }

    @PostMapping("/orders/{orderId}/reservations/release")
    public ResponseEntity<ApiResponse<Void>> releaseOrderReservations(
            Authentication authentication,
            @PathVariable Long orderId,
            @Valid @RequestBody(required = false) ReleaseReservationRequest request
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_UPDATE);
        String reason = request != null ? request.reason() : "Released manually";
        reservationService.releaseReservationsForOrder(orderId, reason);
        return ResponseEntity.ok(ApiResponse.success("Order reservations released", null));
    }

    @PostMapping("/orders/{orderId}/reservations/confirm")
    public ResponseEntity<ApiResponse<List<InventoryTransactionResponse>>> confirmOrderReservations(
            Authentication authentication,
            @PathVariable Long orderId
    ) {
        User actor = requirePermissionAndActor(authentication, InventoryConstants.PERMISSION_INVENTORY_UPDATE);
        return ResponseEntity.ok(ApiResponse.success(
                "Order reservations confirmed",
                reservationService.confirmReservationsForOrder(orderId, actor)
        ));
    }

    @PostMapping("/reservations/expire-overdue")
    public ResponseEntity<ApiResponse<Integer>> expireOverdueReservations(Authentication authentication) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_UPDATE);
        int expiredCount = reservationService.expireOverdueReservations();
        return ResponseEntity.ok(ApiResponse.success("Expired overdue reservations processed", expiredCount));
    }

    @GetMapping("/orders/{orderId}/reservations")
    public ResponseEntity<ApiResponse<List<InventoryReservationResponse>>> getReservationsByOrder(
            Authentication authentication,
            @PathVariable Long orderId
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_VIEW);
        return ResponseEntity.ok(ApiResponse.success(reservationService.getReservationsByOrder(orderId)));
    }

    @GetMapping("/reservations")
    public ResponseEntity<ApiResponse<InventoryPagedResponse<InventoryReservationResponse>>> searchReservations(
            Authentication authentication,
            @RequestParam(required = false) Long orderId,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) ReservationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_VIEW);
        Pageable pageable = buildPageable(page, size, Sort.by(Sort.Direction.DESC, "reservationId"));
        return ResponseEntity.ok(ApiResponse.success(
                reservationService.searchReservations(orderId, warehouseId, status, pageable)
        ));
    }

    // ==================== Stock Adjustments ====================

    @PostMapping("/adjustments")
    public ResponseEntity<ApiResponse<InventoryAdjustmentResponse>> createAdjustment(
            Authentication authentication,
            @Valid @RequestBody CreateAdjustmentRequest request
    ) {
        User actor = requirePermissionAndActor(authentication, InventoryConstants.PERMISSION_INVENTORY_UPDATE);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                "Inventory adjustment submitted",
                adjustmentService.createAdjustment(request, actor)
        ));
    }

    @PostMapping("/adjustments/{adjustmentId}/approve")
    public ResponseEntity<ApiResponse<InventoryAdjustmentResponse>> approveAdjustment(
            Authentication authentication,
            @PathVariable Long adjustmentId,
            @Valid @RequestBody(required = false) ReviewAdjustmentRequest request
    ) {
        User approver = requirePermissionAndActor(authentication, InventoryConstants.PERMISSION_INVENTORY_ADJUST);
        return ResponseEntity.ok(ApiResponse.success(
                "Inventory adjustment approved and applied",
                adjustmentService.approveAdjustment(adjustmentId, request, approver)
        ));
    }

    @PostMapping("/adjustments/{adjustmentId}/reject")
    public ResponseEntity<ApiResponse<InventoryAdjustmentResponse>> rejectAdjustment(
            Authentication authentication,
            @PathVariable Long adjustmentId,
            @Valid @RequestBody(required = false) ReviewAdjustmentRequest request
    ) {
        User reviewer = requirePermissionAndActor(authentication, InventoryConstants.PERMISSION_INVENTORY_ADJUST);
        return ResponseEntity.ok(ApiResponse.success(
                "Inventory adjustment rejected",
                adjustmentService.rejectAdjustment(adjustmentId, request, reviewer)
        ));
    }

    @GetMapping("/adjustments/{adjustmentId}")
    public ResponseEntity<ApiResponse<InventoryAdjustmentResponse>> getAdjustment(
            Authentication authentication,
            @PathVariable Long adjustmentId
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_VIEW);
        return ResponseEntity.ok(ApiResponse.success(adjustmentService.getAdjustment(adjustmentId)));
    }

    @GetMapping("/adjustments")
    public ResponseEntity<ApiResponse<InventoryPagedResponse<InventoryAdjustmentResponse>>> searchAdjustments(
            Authentication authentication,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long variantId,
            @RequestParam(required = false) AdjustmentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_VIEW);
        Pageable pageable = buildPageable(page, size, Sort.by(Sort.Direction.DESC, "adjustmentId"));
        return ResponseEntity.ok(ApiResponse.success(
                adjustmentService.searchAdjustments(warehouseId, variantId, status, pageable)
        ));
    }

    // ==================== Warehouse Transfers ====================

    @PostMapping("/transfers")
    public ResponseEntity<ApiResponse<StockTransferResponse>> createTransfer(
            Authentication authentication,
            @Valid @RequestBody CreateStockTransferRequest request
    ) {
        User actor = requirePermissionAndActor(authentication, InventoryConstants.PERMISSION_INVENTORY_UPDATE);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                "Stock transfer created",
                transferService.createTransfer(request, actor)
        ));
    }

    @PostMapping("/transfers/{transferId}/approve")
    public ResponseEntity<ApiResponse<StockTransferResponse>> approveTransfer(
            Authentication authentication,
            @PathVariable Long transferId
    ) {
        User approver = requirePermissionAndActor(authentication, InventoryConstants.PERMISSION_INVENTORY_ADJUST);
        return ResponseEntity.ok(ApiResponse.success(
                "Stock transfer approved",
                transferService.approveTransfer(transferId, approver)
        ));
    }

    @PostMapping("/transfers/{transferId}/dispatch")
    public ResponseEntity<ApiResponse<StockTransferResponse>> dispatchTransfer(
            Authentication authentication,
            @PathVariable Long transferId,
            @Valid @RequestBody(required = false) DispatchStockTransferRequest request
    ) {
        User dispatcher = requirePermissionAndActor(authentication, InventoryConstants.PERMISSION_INVENTORY_UPDATE);
        return ResponseEntity.ok(ApiResponse.success(
                "Stock transfer dispatched",
                transferService.dispatchTransfer(transferId, request, dispatcher)
        ));
    }

    @PostMapping("/transfers/{transferId}/receive")
    public ResponseEntity<ApiResponse<StockTransferResponse>> receiveTransfer(
            Authentication authentication,
            @PathVariable Long transferId,
            @Valid @RequestBody ReceiveStockTransferRequest request
    ) {
        User receiver = requirePermissionAndActor(authentication, InventoryConstants.PERMISSION_INVENTORY_UPDATE);
        return ResponseEntity.ok(ApiResponse.success(
                "Stock transfer received",
                transferService.receiveTransfer(transferId, request, receiver)
        ));
    }

    @PostMapping("/transfers/{transferId}/cancel")
    public ResponseEntity<ApiResponse<StockTransferResponse>> cancelTransfer(
            Authentication authentication,
            @PathVariable Long transferId,
            @RequestParam(required = false) String reason
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_ADJUST);
        return ResponseEntity.ok(ApiResponse.success(
                "Stock transfer cancelled",
                transferService.cancelTransfer(transferId, reason)
        ));
    }

    @GetMapping("/transfers/{transferId}")
    public ResponseEntity<ApiResponse<StockTransferResponse>> getTransfer(
            Authentication authentication,
            @PathVariable Long transferId
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_VIEW);
        return ResponseEntity.ok(ApiResponse.success(transferService.getTransfer(transferId)));
    }

    @GetMapping("/transfers")
    public ResponseEntity<ApiResponse<InventoryPagedResponse<StockTransferResponse>>> searchTransfers(
            Authentication authentication,
            @RequestParam(required = false) Long sourceWarehouseId,
            @RequestParam(required = false) Long destinationWarehouseId,
            @RequestParam(required = false) TransferStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_VIEW);
        Pageable pageable = buildPageable(page, size, Sort.by(Sort.Direction.DESC, "transferId"));
        return ResponseEntity.ok(ApiResponse.success(
                transferService.searchTransfers(sourceWarehouseId, destinationWarehouseId, status, pageable)
        ));
    }

    // ==================== Alerts & Reporting ====================

    @PostMapping("/alerts/scan")
    public ResponseEntity<ApiResponse<List<InventoryAlertResponse>>> scanAlerts(
            Authentication authentication,
            @RequestParam(required = false) BigDecimal lowStockThreshold,
            @RequestParam(required = false) Integer warningDays
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_UPDATE);
        return ResponseEntity.ok(ApiResponse.success(
                "Inventory alert scan completed",
                alertService.scanAlerts(lowStockThreshold, warningDays)
        ));
    }

    @PatchMapping("/alerts/{alertId}/status")
    public ResponseEntity<ApiResponse<InventoryAlertResponse>> updateAlertStatus(
            Authentication authentication,
            @PathVariable Long alertId,
            @Valid @RequestBody UpdateAlertStatusRequest request
    ) {
        User actor = requirePermissionAndActor(authentication, InventoryConstants.PERMISSION_INVENTORY_UPDATE);
        return ResponseEntity.ok(ApiResponse.success(
                "Alert status updated",
                alertService.updateAlertStatus(alertId, request, actor)
        ));
    }

    @GetMapping("/alerts")
    public ResponseEntity<ApiResponse<InventoryPagedResponse<InventoryAlertResponse>>> searchAlerts(
            Authentication authentication,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) AlertType alertType,
            @RequestParam(required = false) AlertStatus alertStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_VIEW);
        Pageable pageable = buildPageable(page, size, Sort.by(Sort.Direction.DESC, "alertId"));
        return ResponseEntity.ok(ApiResponse.success(
                alertService.searchAlerts(warehouseId, alertType, alertStatus, pageable)
        ));
    }

    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<InventoryPagedResponse<InventoryTransactionResponse>>> getTransactions(
            Authentication authentication,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long variantId,
            @RequestParam(required = false) InventoryTransactionType transactionType,
            @RequestParam(required = false) StockDirection direction,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_VIEW);
        Pageable pageable = buildPageable(page, size, Sort.by(Sort.Direction.DESC, "transactionId"));
        return ResponseEntity.ok(ApiResponse.success(
                reportingService.getMovementReport(
                        warehouseId, variantId, transactionType, direction, fromDate, toDate, pageable
                )
        ));
    }

    @GetMapping("/reports/warehouses/{warehouseId}/summary")
    public ResponseEntity<ApiResponse<WarehouseStockSummaryResponse>> getWarehouseSummary(
            Authentication authentication,
            @PathVariable Long warehouseId
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_VIEW);
        return ResponseEntity.ok(ApiResponse.success(reportingService.getWarehouseStockSummary(warehouseId)));
    }

    @GetMapping("/reports/valuation")
    public ResponseEntity<ApiResponse<InventoryValuationResponse>> getInventoryValuation(
            Authentication authentication,
            @RequestParam(required = false) Long warehouseId
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_VIEW);
        return ResponseEntity.ok(ApiResponse.success(reportingService.getInventoryValuation(warehouseId)));
    }

    @GetMapping("/reports/low-stock")
    public ResponseEntity<ApiResponse<List<InventoryStockResponse>>> getLowStockReport(
            Authentication authentication,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) BigDecimal threshold
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_VIEW);
        return ResponseEntity.ok(ApiResponse.success(reportingService.getLowStockReport(warehouseId, threshold)));
    }

    @GetMapping("/reports/expiring-batches")
    public ResponseEntity<ApiResponse<List<InventoryBatchResponse>>> getExpiringBatchesReport(
            Authentication authentication,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(defaultValue = "30") int warningDays
    ) {
        requirePermission(authentication, InventoryConstants.PERMISSION_INVENTORY_VIEW);
        return ResponseEntity.ok(ApiResponse.success(
                reportingService.getExpiringBatchesReport(warehouseId, warningDays)
        ));
    }

    private void requirePermission(Authentication authentication, String permission) {
        authorizationService.requirePermission(authentication, permission);
    }

    private User requirePermissionAndActor(Authentication authentication, String permission) {
        authorizationService.requirePermission(authentication, permission);
        return userResolver.requireActiveAuthenticatedUser(authentication);
    }

    private Pageable buildPageable(int page, int size, Sort sort) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), InventoryConstants.MAX_PAGE_SIZE);
        return PageRequest.of(safePage, safeSize, sort);
    }
}
