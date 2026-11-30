package com.goldenlife.backend.modules.order.service;

import com.goldenlife.backend.modules.order.dto.request.CreateOrderRequest;
import com.goldenlife.backend.modules.order.dto.request.OrderSearchRequest;
import com.goldenlife.backend.modules.order.dto.request.UpdateOrderStatusRequest;
import com.goldenlife.backend.modules.order.dto.response.OrderPagedResponse;
import com.goldenlife.backend.modules.order.dto.response.OrderResponse;
import com.goldenlife.backend.modules.order.dto.response.OrderSummaryResponse;
import com.goldenlife.backend.modules.order.enums.OrderStatus;
import org.springframework.data.domain.Pageable;

public interface OrderService {

    OrderResponse createOrder(Long authenticatedUserId, CreateOrderRequest request);

    OrderResponse getCustomerOrder(Long authenticatedUserId, Long orderId);

    OrderResponse getCustomerOrderByReference(Long authenticatedUserId, String orderNumber);

    OrderPagedResponse<OrderSummaryResponse> getCustomerOrders(Long authenticatedUserId, OrderStatus status, Pageable pageable);

    OrderResponse getAdminOrder(Long orderId);

    OrderPagedResponse<OrderSummaryResponse> searchOrdersForAdmin(OrderSearchRequest filter, Pageable pageable);

    OrderResponse updateOrderStatusAsAdmin(Long adminUserId, Long orderId, UpdateOrderStatusRequest request);
}
