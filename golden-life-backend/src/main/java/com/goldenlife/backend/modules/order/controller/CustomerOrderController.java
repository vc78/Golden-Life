package com.goldenlife.backend.modules.order.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.order.dto.request.CancelOrderRequest;
import com.goldenlife.backend.modules.order.dto.request.CreateOrderRequest;
import com.goldenlife.backend.modules.order.dto.request.ReturnRequest;
import com.goldenlife.backend.modules.order.dto.response.InvoiceResponse;
import com.goldenlife.backend.modules.order.dto.response.OrderCancellationResponse;
import com.goldenlife.backend.modules.order.dto.response.OrderPagedResponse;
import com.goldenlife.backend.modules.order.dto.response.OrderResponse;
import com.goldenlife.backend.modules.order.dto.response.OrderSummaryResponse;
import com.goldenlife.backend.modules.order.dto.response.RefundResponse;
import com.goldenlife.backend.modules.order.dto.response.ReturnResponse;
import com.goldenlife.backend.modules.order.dto.response.ShipmentResponse;
import com.goldenlife.backend.modules.order.enums.OrderStatus;
import com.goldenlife.backend.modules.order.service.OrderCancellationService;
import com.goldenlife.backend.modules.order.service.OrderInvoiceService;
import com.goldenlife.backend.modules.order.service.OrderReturnService;
import com.goldenlife.backend.modules.order.service.OrderService;
import com.goldenlife.backend.modules.order.service.OrderShipmentService;
import com.goldenlife.backend.modules.security.service.SecurityContextUserResolver;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class CustomerOrderController {

    private final OrderService orderService;
    private final OrderCancellationService cancellationService;
    private final OrderReturnService returnService;
    private final OrderInvoiceService invoiceService;
    private final OrderShipmentService shipmentService;
    private final SecurityContextUserResolver userResolver;

    public CustomerOrderController(
            OrderService orderService,
            OrderCancellationService cancellationService,
            OrderReturnService returnService,
            OrderInvoiceService invoiceService,
            OrderShipmentService shipmentService,
            SecurityContextUserResolver userResolver
    ) {
        this.orderService = orderService;
        this.cancellationService = cancellationService;
        this.returnService = returnService;
        this.invoiceService = invoiceService;
        this.shipmentService = shipmentService;
        this.userResolver = userResolver;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        OrderResponse created = orderService.createOrder(currentUser.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Order created successfully", created));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<OrderPagedResponse<OrderSummaryResponse>>> listMyOrders(
            @RequestParam(required = false) OrderStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Orders retrieved successfully",
                orderService.getCustomerOrders(currentUser.getUserId(), status, pageable)
        ));
    }

    @GetMapping("/{orderId:\\d+}")
    public ResponseEntity<ApiResponse<OrderResponse>> getMyOrder(
            @PathVariable Long orderId,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Order retrieved successfully",
                orderService.getCustomerOrder(currentUser.getUserId(), orderId)
        ));
    }

    @GetMapping("/reference/{orderReference}")
    public ResponseEntity<ApiResponse<OrderResponse>> getMyOrderByReference(
            @PathVariable String orderReference,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Order retrieved successfully",
                orderService.getCustomerOrderByReference(currentUser.getUserId(), orderReference)
        ));
    }

    @PostMapping("/{orderId:\\d+}/cancel")
    public ResponseEntity<ApiResponse<OrderCancellationResponse>> cancelMyOrder(
            @PathVariable Long orderId,
            @Valid @RequestBody CancelOrderRequest request,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Order cancelled successfully",
                cancellationService.cancelCustomerOrder(currentUser.getUserId(), orderId, request)
        ));
    }

    @PostMapping("/{orderId:\\d+}/returns")
    public ResponseEntity<ApiResponse<ReturnResponse>> createReturn(
            @PathVariable Long orderId,
            @Valid @RequestBody ReturnRequest request,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        ReturnResponse created = returnService.createReturnRequest(currentUser.getUserId(), orderId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Return request created successfully", created));
    }

    @GetMapping("/{orderId:\\d+}/returns")
    public ResponseEntity<ApiResponse<List<ReturnResponse>>> getMyOrderReturns(
            @PathVariable Long orderId,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Order returns retrieved successfully",
                returnService.getCustomerOrderReturns(currentUser.getUserId(), orderId)
        ));
    }

    @GetMapping("/{orderId:\\d+}/refunds")
    public ResponseEntity<ApiResponse<List<RefundResponse>>> getMyOrderRefunds(
            @PathVariable Long orderId,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Order refunds retrieved successfully",
                returnService.getOrderRefundsForCustomer(currentUser.getUserId(), orderId)
        ));
    }

    @GetMapping("/{orderId:\\d+}/invoice")
    public ResponseEntity<ApiResponse<InvoiceResponse>> getMyOrderInvoice(
            @PathVariable Long orderId,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Order invoice retrieved successfully",
                invoiceService.getCustomerInvoice(currentUser.getUserId(), orderId)
        ));
    }

    @GetMapping("/{orderId:\\d+}/shipment")
    public ResponseEntity<ApiResponse<List<ShipmentResponse>>> getMyOrderShipments(
            @PathVariable Long orderId,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Order shipments retrieved successfully",
                shipmentService.getCustomerShipments(currentUser.getUserId(), orderId)
        ));
    }
}
