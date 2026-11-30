package com.goldenlife.backend.modules.order.service;

import com.goldenlife.backend.modules.order.dto.request.CancelOrderRequest;
import com.goldenlife.backend.modules.order.dto.response.OrderCancellationResponse;

public interface OrderCancellationService {

    OrderCancellationResponse cancelCustomerOrder(Long authenticatedUserId, Long orderId, CancelOrderRequest request);

    OrderCancellationResponse cancelOrderAsAdmin(Long adminUserId, Long orderId, CancelOrderRequest request);
}
