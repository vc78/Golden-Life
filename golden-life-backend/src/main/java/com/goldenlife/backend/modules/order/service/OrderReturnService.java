package com.goldenlife.backend.modules.order.service;

import com.goldenlife.backend.modules.order.dto.request.AdminReturnDecisionRequest;
import com.goldenlife.backend.modules.order.dto.request.ReturnRequest;
import com.goldenlife.backend.modules.order.dto.response.RefundResponse;
import com.goldenlife.backend.modules.order.dto.response.ReturnResponse;

import java.util.List;

public interface OrderReturnService {

    ReturnResponse createReturnRequest(Long authenticatedUserId, Long orderId, ReturnRequest request);

    List<ReturnResponse> getCustomerOrderReturns(Long authenticatedUserId, Long orderId);

    ReturnResponse approveReturn(Long adminUserId, Long orderId, Long returnId, AdminReturnDecisionRequest request);

    ReturnResponse rejectReturn(Long adminUserId, Long orderId, Long returnId, AdminReturnDecisionRequest request);

    List<RefundResponse> getOrderRefundsForCustomer(Long authenticatedUserId, Long orderId);

    List<RefundResponse> getOrderRefundsForAdmin(Long orderId);
}
