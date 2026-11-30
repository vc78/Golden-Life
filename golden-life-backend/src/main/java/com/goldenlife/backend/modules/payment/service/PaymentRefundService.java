package com.goldenlife.backend.modules.payment.service;

import com.goldenlife.backend.modules.payment.dto.request.AdminRefundRequest;
import com.goldenlife.backend.modules.payment.dto.request.CustomerRefundRequest;
import com.goldenlife.backend.modules.payment.dto.response.PaymentRefundResponse;

import java.util.List;

public interface PaymentRefundService {

    PaymentRefundResponse requestCustomerRefund(Long authenticatedUserId, CustomerRefundRequest request);

    PaymentRefundResponse initiateAdminRefund(Long adminUserId, Long paymentId, AdminRefundRequest request);

    PaymentRefundResponse getCustomerRefund(Long authenticatedUserId, Long paymentRefundId);

    List<PaymentRefundResponse> getRefundsForPayment(Long paymentId);
}
