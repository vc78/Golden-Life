package com.goldenlife.backend.modules.procurement.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.procurement.dto.*;
import com.goldenlife.backend.modules.procurement.service.ProcurementService;
import com.goldenlife.backend.modules.user.service.AuthenticatedUserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/procurement")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','INVENTORY_MANAGER','FINANCE_ADMIN')")
public class ProcurementController {

    private final ProcurementService procurementService;
    private final AuthenticatedUserService authenticatedUserService;

    public ProcurementController(
            ProcurementService procurementService,
            AuthenticatedUserService authenticatedUserService
    ) {
        this.procurementService = procurementService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @PostMapping("/suppliers")
    public ResponseEntity<ApiResponse<SupplierResponse>> createSupplier(
            @Valid @RequestBody CreateSupplierRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Supplier created", procurementService.createSupplier(request)));
    }

    @GetMapping("/suppliers")
    public ResponseEntity<ApiResponse<Page<SupplierResponse>>> listSuppliers(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.success("Suppliers retrieved", procurementService.listSuppliers(pageable)));
    }

    @PostMapping("/purchase-orders")
    public ResponseEntity<ApiResponse<PurchaseOrderResponse>> createPurchaseOrder(
            @Valid @RequestBody CreatePurchaseOrderRequest request,
            Authentication authentication
    ) {
        Long actorId = authenticatedUserService.requireActiveAuthenticatedUser(authentication).getUserId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Purchase order created", procurementService.createPurchaseOrder(request, actorId)));
    }

    @PostMapping("/purchase-orders/{purchaseOrderId:\\d+}/approve")
    public ResponseEntity<ApiResponse<PurchaseOrderResponse>> approvePurchaseOrder(
            @PathVariable Long purchaseOrderId,
            Authentication authentication
    ) {
        Long actorId = authenticatedUserService.requireActiveAuthenticatedUser(authentication).getUserId();
        return ResponseEntity.ok(ApiResponse.success(
                "Purchase order approved",
                procurementService.approvePurchaseOrder(purchaseOrderId, actorId)
        ));
    }

    @GetMapping("/purchase-orders")
    public ResponseEntity<ApiResponse<Page<PurchaseOrderResponse>>> listPurchaseOrders(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.success("Purchase orders retrieved", procurementService.listPurchaseOrders(pageable)));
    }

    @PostMapping("/goods-receipts")
    public ResponseEntity<ApiResponse<GoodsReceiptResponse>> receiveGoods(
            @Valid @RequestBody CreateGoodsReceiptRequest request,
            Authentication authentication
    ) {
        Long actorId = authenticatedUserService.requireActiveAuthenticatedUser(authentication).getUserId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Goods receipt recorded", procurementService.receiveGoods(request, actorId)));
    }
}
