package com.goldenlife.backend.modules.payment.gateway;

import com.goldenlife.backend.modules.payment.gateway.dto.GatewayPaymentRequest;
import com.goldenlife.backend.modules.payment.gateway.dto.GatewayPaymentResponse;
import com.goldenlife.backend.modules.payment.gateway.dto.GatewayRefundRequest;
import com.goldenlife.backend.modules.payment.gateway.dto.GatewayRefundResponse;
import com.goldenlife.backend.modules.payment.gateway.dto.ParsedWebhookEvent;

public interface PaymentGateway {

    String providerCode();

    boolean isConfigured();

    GatewayPaymentResponse createGatewayOrder(GatewayPaymentRequest request);

    boolean verifyCheckoutSignature(String providerOrderId, String providerPaymentId, String signature);

    ParsedWebhookEvent verifyAndParseWebhook(String rawPayload, String signatureHeader, String eventIdHeader, String timestampHeader);

    GatewayRefundResponse initiateRefund(GatewayRefundRequest request);
}
