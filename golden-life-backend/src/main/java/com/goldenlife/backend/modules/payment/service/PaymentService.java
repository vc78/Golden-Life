package com.goldenlife.backend.modules.payment.service;

import com.goldenlife.backend.modules.payment.dto.request.InitiatePaymentRequest;
import com.goldenlife.backend.modules.payment.dto.request.VerifyCheckoutCallbackRequest;
import com.goldenlife.backend.modules.payment.dto.response.PaymentPagedResponse;
import com.goldenlife.backend.modules.payment.dto.response.PaymentResponse;
import com.goldenlife.backend.modules.payment.enums.PaymentStatus;
import org.springframework.data.domain.Pageable;

public interface PaymentService {

    PaymentResponse initiatePayment(Long authenticatedUserId, InitiatePaymentRequest request);

    PaymentResponse verifyCheckoutCallback(Long authenticatedUserId, VerifyCheckoutCallbackRequest request);

    PaymentResponse cancelPendingPayment(Long authenticatedUserId, Long paymentId);

    PaymentResponse getCustomerPayment(Long authenticatedUserId, Long paymentId);

    PaymentResponse getCustomerPaymentByReference(Long authenticatedUserId, String paymentNumber);

    PaymentPagedResponse<PaymentResponse> getCustomerPaymentHistory(Long authenticatedUserId, Pageable pageable);

    PaymentResponse getAdminPayment(Long paymentId);

    PaymentPagedResponse<PaymentResponse> getAdminPaymentsByStatus(PaymentStatus status, Pageable pageable);
}
