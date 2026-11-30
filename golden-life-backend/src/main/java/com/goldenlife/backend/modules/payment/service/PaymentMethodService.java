package com.goldenlife.backend.modules.payment.service;

import com.goldenlife.backend.modules.payment.dto.response.PaymentMethodResponse;

import java.util.List;

public interface PaymentMethodService {

    List<PaymentMethodResponse> getActivePaymentMethods();

    List<PaymentMethodResponse> getAllPaymentMethodsForAdmin();

    PaymentMethodResponse setPaymentMethodActive(Long methodId, boolean active);
}
