package com.goldenlife.backend.modules.payment.integration;

import com.goldenlife.backend.modules.order.integration.OrderPaymentIntegrationPort;
import com.goldenlife.backend.modules.payment.dto.request.AdminRefundRequest;
import com.goldenlife.backend.modules.payment.dto.request.InitiatePaymentRequest;
import com.goldenlife.backend.modules.payment.dto.response.PaymentRefundResponse;
import com.goldenlife.backend.modules.payment.dto.response.PaymentResponse;
import com.goldenlife.backend.modules.payment.entity.Payment;
import com.goldenlife.backend.modules.payment.enums.PaymentRefundMethod;
import com.goldenlife.backend.modules.payment.enums.PaymentRefundReason;
import com.goldenlife.backend.modules.payment.enums.PaymentRefundStatus;
import com.goldenlife.backend.modules.payment.enums.PaymentStatus;
import com.goldenlife.backend.modules.payment.exception.PaymentInitiationException;
import com.goldenlife.backend.modules.payment.repository.PaymentRepository;
import com.goldenlife.backend.modules.payment.service.PaymentRefundService;
import com.goldenlife.backend.modules.payment.service.PaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Bridges Order module's OrderPaymentIntegrationPort into Payment module workflows.
 */
@Service
public class OrderPaymentIntegrationAdapter implements OrderPaymentIntegrationPort {

    private final PaymentService paymentService;
    private final PaymentRefundService refundService;
    private final PaymentRepository paymentRepository;

    public OrderPaymentIntegrationAdapter(
            PaymentService paymentService,
            PaymentRefundService refundService,
            PaymentRepository paymentRepository
    ) {
        this.paymentService = paymentService;
        this.refundService = refundService;
        this.paymentRepository = paymentRepository;
    }

    @Override
    public PaymentInitiationResult initiatePayment(
            Long orderId,
            String orderNumber,
            Long userId,
            BigDecimal amount,
            String currencyCode,
            String idempotencyKey
    ) {
        try {
            PaymentResponse resp = paymentService.initiatePayment(
                    userId, new InitiatePaymentRequest(orderId, null, null, idempotencyKey)
            );
            return new PaymentInitiationResult(true, resp.paymentNumber(), "Payment initiated");
        } catch (PaymentInitiationException ex) {
            return new PaymentInitiationResult(false, null, ex.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isOrderPaymentCaptured(Long orderId) {
        return paymentRepository.existsByOrder_OrderIdAndPaymentStatusIn(
                orderId,
                List.of(PaymentStatus.CAPTURED, PaymentStatus.PARTIALLY_REFUNDED, PaymentStatus.REFUNDED)
        );
    }

    @Override
    public RefundInitiationResult initiateRefund(
            Long orderId,
            Long refundId,
            String refundReference,
            BigDecimal refundAmount,
            String reason
    ) {
        List<Payment> payments = paymentRepository.findByOrder_OrderIdOrderByPaymentIdDesc(orderId);
        Payment captured = payments.stream()
                .filter(p -> p.getPaymentStatus() == PaymentStatus.CAPTURED
                        || p.getPaymentStatus() == PaymentStatus.PARTIALLY_REFUNDED)
                .findFirst()
                .orElse(null);

        if (captured == null) {
            return new RefundInitiationResult(false, null, "No captured payment available to refund for order " + orderId);
        }

        PaymentRefundResponse response = refundService.initiateAdminRefund(
                captured.getUser().getUserId(),
                captured.getPaymentId(),
                new AdminRefundRequest(
                        refundAmount,
                        PaymentRefundReason.ORDER_CANCELLED,
                        PaymentRefundMethod.ORIGINAL_PAYMENT_METHOD,
                        refundId,
                        reason
                )
        );
        boolean accepted = response.refundStatus() == PaymentRefundStatus.PROCESSING
                || response.refundStatus() == PaymentRefundStatus.PROCESSED;
        return new RefundInitiationResult(
                accepted,
                response.gatewayRefundId(),
                accepted ? "Refund accepted for processing" : "Gateway refund initiation failed"
        );
    }
}
