package com.goldenlife.backend.modules.order.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.order.constants.OrderConstants;
import com.goldenlife.backend.modules.order.dto.request.AdminReturnDecisionRequest;
import com.goldenlife.backend.modules.order.dto.request.CancelOrderRequest;
import com.goldenlife.backend.modules.order.dto.request.CreateShipmentRequest;
import com.goldenlife.backend.modules.order.dto.request.GenerateInvoiceRequest;
import com.goldenlife.backend.modules.order.dto.request.OrderSearchRequest;
import com.goldenlife.backend.modules.order.dto.request.UpdateOrderStatusRequest;
import com.goldenlife.backend.modules.order.dto.request.UpdateShipmentStatusRequest;
import com.goldenlife.backend.modules.order.dto.response.InvoiceResponse;
import com.goldenlife.backend.modules.order.dto.response.OrderCancellationResponse;
import com.goldenlife.backend.modules.order.dto.response.OrderPagedResponse;
import com.goldenlife.backend.modules.order.dto.response.OrderResponse;
import com.goldenlife.backend.modules.order.dto.response.OrderSummaryResponse;
import com.goldenlife.backend.modules.order.dto.response.RefundResponse;
import com.goldenlife.backend.modules.order.dto.response.ReturnResponse;
import com.goldenlife.backend.modules.order.dto.response.ShipmentResponse;
import com.goldenlife.backend.modules.order.enums.OrderStatus;
import com.goldenlife.backend.modules.order.enums.OrderType;
import com.goldenlife.backend.modules.order.service.OrderCancellationService;
import com.goldenlife.backend.modules.order.service.OrderInvoiceService;
import com.goldenlife.backend.modules.order.service.OrderReturnService;
import com.goldenlife.backend.modules.order.service.OrderService;
import com.goldenlife.backend.modules.order.service.OrderShipmentService;
import com.goldenlife.backend.modules.security.service.AuthorizationEvaluationService;
import com.goldenlife.backend.modules.security.service.SecurityContextUserResolver;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/orders")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','ORDER_MANAGER','FINANCE_ADMIN') or hasAnyAuthority('ORDER_VIEW','ORDER_UPDATE','ORDER_CANCEL','ORDER_REFUND')")
public class AdminOrderController {

    private final OrderService orderService;
    private final OrderCancellationService cancellationService;
    private final OrderReturnService returnService;
    private final OrderInvoiceService invoiceService;
    private final OrderShipmentService shipmentService;
    private final AuthorizationEvaluationService evaluationService;
    private final SecurityContextUserResolver userResolver;

    public AdminOrderController(
            OrderService orderService,
            OrderCancellationService cancellationService,
            OrderReturnService returnService,
            OrderInvoiceService invoiceService,
            OrderShipmentService shipmentService,
            AuthorizationEvaluationService evaluationService,
            SecurityContextUserResolver userResolver
    ) {
        this.orderService = orderService;
        this.cancellationService = cancellationService;
        this.returnService = returnService;
        this.invoiceService = invoiceService;
        this.shipmentService = shipmentService;
        this.evaluationService = evaluationService;
        this.userResolver = userResolver;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<OrderPagedResponse<OrderSummaryResponse>>> searchOrders(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String orderNumber,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) OrderType orderType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createdFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createdTo,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            Authentication authentication
    ) {
        // Require ORDER_UPDATE so basic CUSTOMER role (which holds ORDER_VIEW) cannot list all orders
        evaluationService.requirePermission(authentication, OrderConstants.PERMISSION_ORDER_UPDATE);
        OrderSearchRequest filter = new OrderSearchRequest(userId, orderNumber, status, orderType, createdFrom, createdTo);
        return ResponseEntity.ok(ApiResponse.success(
                "Orders retrieved successfully",
                orderService.searchOrdersForAdmin(filter, pageable)
        ));
    }

    @GetMapping("/{orderId:\\d+}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrder(
            @PathVariable Long orderId,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, OrderConstants.PERMISSION_ORDER_UPDATE);
        return ResponseEntity.ok(ApiResponse.success(
                "Order retrieved successfully",
                orderService.getAdminOrder(orderId)
        ));
    }

    @PatchMapping("/{orderId:\\d+}/status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, OrderConstants.PERMISSION_ORDER_UPDATE);
        User admin = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Order status updated successfully",
                orderService.updateOrderStatusAsAdmin(admin.getUserId(), orderId, request)
        ));
    }

    @PostMapping("/{orderId:\\d+}/cancel")
    public ResponseEntity<ApiResponse<OrderCancellationResponse>> cancelOrder(
            @PathVariable Long orderId,
            @Valid @RequestBody CancelOrderRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, OrderConstants.PERMISSION_ORDER_CANCEL);
        User admin = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Order cancelled by administrator",
                cancellationService.cancelOrderAsAdmin(admin.getUserId(), orderId, request)
        ));
    }

    @PostMapping("/{orderId:\\d+}/returns/{returnId:\\d+}/approve")
    public ResponseEntity<ApiResponse<ReturnResponse>> approveReturn(
            @PathVariable Long orderId,
            @PathVariable Long returnId,
            @Valid @RequestBody(required = false) AdminReturnDecisionRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, OrderConstants.PERMISSION_ORDER_UPDATE);
        User admin = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Return request approved",
                returnService.approveReturn(admin.getUserId(), orderId, returnId, request)
        ));
    }

    @PostMapping("/{orderId:\\d+}/returns/{returnId:\\d+}/reject")
    public ResponseEntity<ApiResponse<ReturnResponse>> rejectReturn(
            @PathVariable Long orderId,
            @PathVariable Long returnId,
            @Valid @RequestBody(required = false) AdminReturnDecisionRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, OrderConstants.PERMISSION_ORDER_UPDATE);
        User admin = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Return request rejected",
                returnService.rejectReturn(admin.getUserId(), orderId, returnId, request)
        ));
    }

    @PostMapping("/{orderId:\\d+}/invoice")
    public ResponseEntity<ApiResponse<InvoiceResponse>> generateInvoice(
            @PathVariable Long orderId,
            @Valid @RequestBody(required = false) GenerateInvoiceRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, OrderConstants.PERMISSION_ORDER_UPDATE);
        InvoiceResponse invoice = invoiceService.generateInvoiceForOrder(orderId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Invoice generated successfully", invoice));
    }

    @GetMapping("/{orderId:\\d+}/refunds")
    public ResponseEntity<ApiResponse<List<RefundResponse>>> getOrderRefunds(
            @PathVariable Long orderId,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, OrderConstants.PERMISSION_ORDER_UPDATE);
        return ResponseEntity.ok(ApiResponse.success(
                "Order refunds retrieved successfully",
                returnService.getOrderRefundsForAdmin(orderId)
        ));
    }

    @PostMapping("/{orderId:\\d+}/shipments")
    public ResponseEntity<ApiResponse<ShipmentResponse>> createShipment(
            @PathVariable Long orderId,
            @Valid @RequestBody CreateShipmentRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, OrderConstants.PERMISSION_DELIVERY_MANAGE);
        User admin = userResolver.requireActiveAuthenticatedUser(authentication);
        ShipmentResponse created = shipmentService.createShipment(admin.getUserId(), orderId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Shipment created successfully", created));
    }

    @PatchMapping("/{orderId:\\d+}/shipments/{shipmentId:\\d+}")
    public ResponseEntity<ApiResponse<ShipmentResponse>> updateShipmentStatus(
            @PathVariable Long orderId,
            @PathVariable Long shipmentId,
            @Valid @RequestBody UpdateShipmentStatusRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, OrderConstants.PERMISSION_DELIVERY_MANAGE);
        User admin = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Shipment updated successfully",
                shipmentService.updateShipmentStatus(admin.getUserId(), orderId, shipmentId, request)
        ));
    }
}
