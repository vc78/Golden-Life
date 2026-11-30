package com.goldenlife.backend.modules.payment.dto.response;

import com.goldenlife.backend.modules.payment.enums.PaymentMethodType;

public record PaymentMethodResponse(
        Long paymentMethodId,
        String methodCode,
        String methodName,
        PaymentMethodType methodType,
        String paymentProvider,
        boolean online,
        boolean supportsRefunds,
        boolean active,
        short displayOrder
) {
}
