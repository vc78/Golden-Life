package com.goldenlife.backend.modules.payment.service.impl;

import com.goldenlife.backend.modules.order.entity.OrderEntity;
import com.goldenlife.backend.modules.order.enums.OrderStatus;
import com.goldenlife.backend.modules.order.exception.OrderNotFoundException;
import com.goldenlife.backend.modules.order.repository.OrderEntityRepository;
import com.goldenlife.backend.modules.payment.audit.PaymentAuditService;
import com.goldenlife.backend.modules.payment.constants.PaymentConstants;
import com.goldenlife.backend.modules.payment.entity.Payment;
import com.goldenlife.backend.modules.payment.entity.PaymentGatewayLog;
import com.goldenlife.backend.modules.payment.entity.PaymentMethod;
import com.goldenlife.backend.modules.payment.entity.PaymentTransaction;
import com.goldenlife.backend.modules.payment.enums.GatewayLogDirection;
import com.goldenlife.backend.modules.payment.enums.GatewayLogEventType;
import com.goldenlife.backend.modules.payment.enums.GatewayProcessingStatus;
import com.goldenlife.backend.modules.payment.enums.PaymentAuditActionType;
import com.goldenlife.backend.modules.payment.enums.PaymentStatus;
import com.goldenlife.backend.modules.payment.enums.PaymentTransactionStatus;
import com.goldenlife.backend.modules.payment.enums.PaymentTransactionType;
import com.goldenlife.backend.modules.payment.exception.InvalidPaymentAmountException;
import com.goldenlife.backend.modules.payment.exception.PaymentAlreadyCompletedException;
import com.goldenlife.backend.modules.payment.exception.PaymentInitiationException;
import com.goldenlife.backend.modules.payment.exception.PaymentNotFoundException;
import com.goldenlife.backend.modules.payment.exception.PaymentOwnershipException;
import com.goldenlife.backend.modules.payment.gateway.dto.GatewayPaymentResponse;
import com.goldenlife.backend.modules.payment.repository.PaymentGatewayLogRepository;
import com.goldenlife.backend.modules.payment.repository.PaymentMethodRepository;
import com.goldenlife.backend.modules.payment.repository.PaymentRepository;
import com.goldenlife.backend.modules.payment.repository.PaymentTransactionRepository;
import com.goldenlife.backend.modules.payment.validation.PaymentReferenceGenerator;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Handles short, isolated database transactions around external payment gateway network calls.
 */
@Service
public class PaymentPersistenceHelper {

    private final PaymentRepository paymentRepository;
    private final PaymentMethodRepository methodRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final PaymentGatewayLogRepository gatewayLogRepository;
    private final OrderEntityRepository orderRepository;
    private final UserRepository userRepository;
    private final PaymentAuditService auditService;

    public PaymentPersistenceHelper(
            PaymentRepository paymentRepository,
            PaymentMethodRepository methodRepository,
            PaymentTransactionRepository transactionRepository,
            PaymentGatewayLogRepository gatewayLogRepository,
            OrderEntityRepository orderRepository,
            UserRepository userRepository,
            PaymentAuditService auditService
    ) {
        this.paymentRepository = paymentRepository;
        this.methodRepository = methodRepository;
        this.transactionRepository = transactionRepository;
        this.gatewayLogRepository = gatewayLogRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @Transactional
    public PreparedInitiation preparePaymentAttempt(
            Long userId,
            Long orderId,
            Long paymentMethodId,
            String providerOverride,
            String rawIdempotencyKey
    ) {
        String scopedKey = (rawIdempotencyKey != null && !rawIdempotencyKey.isBlank())
                ? userId + ":" + rawIdempotencyKey.trim()
                : userId + ":" + orderId + ":" + PaymentReferenceGenerator.generate("KEY");

        var existingOpt = paymentRepository.findByIdempotencyKey(scopedKey);
        if (existingOpt.isPresent()) {
            Payment existing = existingOpt.get();
            if (!existing.getUser().getUserId().equals(userId)) {
                throw new PaymentOwnershipException("Payment does not belong to authenticated customer");
            }
            return new PreparedInitiation(existing, null, true);
        }

        OrderEntity order = orderRepository.findWithUserByOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));
        if (!order.getUser().getUserId().equals(userId)) {
            throw new PaymentOwnershipException("Order does not belong to authenticated customer");
        }
        if (order.getOrderStatus() != OrderStatus.PENDING_CONFIRMATION) {
            throw new PaymentInitiationException("Order is not eligible for payment in status: " + order.getOrderStatus());
        }
        if (order.getGrandTotal() == null || order.getGrandTotal().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidPaymentAmountException("Order payable amount must be positive");
        }
        if (paymentRepository.existsByOrder_OrderIdAndPaymentStatusIn(orderId,
                List.of(PaymentStatus.CAPTURED, PaymentStatus.PARTIALLY_REFUNDED, PaymentStatus.REFUNDED))) {
            throw new PaymentAlreadyCompletedException("Order has already been paid");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Authenticated customer not found"));

        PaymentMethod method = null;
        if (paymentMethodId != null) {
            method = methodRepository.findById(paymentMethodId)
                    .orElseThrow(() -> new PaymentNotFoundException("Payment method not found with id: " + paymentMethodId));
            if (!method.isActive()) {
                throw new PaymentInitiationException("Payment method is currently inactive: " + method.getMethodCode());
            }
        }

        String provider = resolveProvider(providerOverride, method);

        Payment payment = new Payment();
        payment.setPaymentNumber(PaymentReferenceGenerator.generate("GL-PAY"));
        payment.setOrder(order);
        payment.setUser(user);
        payment.setPaymentMethod(method);
        payment.setPaymentProvider(provider);
        payment.setPaymentStatus(PaymentStatus.INITIATED);
        payment.setCurrencyCode(order.getCurrencyCode());
        payment.setPaymentAmount(order.getGrandTotal());
        payment.setIdempotencyKey(scopedKey);
        payment.setInitiatedAt(LocalDateTime.now());
        Payment savedPayment = paymentRepository.save(payment);

        PaymentTransaction tx = new PaymentTransaction();
        tx.setPayment(savedPayment);
        tx.setTransactionReference(PaymentReferenceGenerator.generate("GL-TXN"));
        tx.setTransactionType(PaymentTransactionType.PAYMENT_INITIATION);
        tx.setTransactionStatus(PaymentTransactionStatus.INITIATED);
        tx.setTransactionAmount(savedPayment.getPaymentAmount());
        tx.setCurrencyCode(savedPayment.getCurrencyCode());
        tx.setRequestReference(savedPayment.getIdempotencyKey());
        PaymentTransaction savedTx = transactionRepository.save(tx);

        auditService.recordAudit(
                user, savedPayment, null, PaymentAuditActionType.PAYMENT_CREATED,
                "PAYMENT", savedPayment.getPaymentId(), null, null,
                "Payment initiated for order " + order.getOrderNumber()
        );

        return new PreparedInitiation(savedPayment, savedTx, false);
    }

    @Transactional
    public Payment recordGatewayInitiationResult(
            Long paymentId,
            Long transactionId,
            GatewayPaymentResponse gatewayResponse
    ) {
        Payment payment = paymentRepository.findWithLockByPaymentId(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with id: " + paymentId));
        PaymentTransaction tx = transactionId != null
                ? transactionRepository.findById(transactionId).orElse(null)
                : null;

        LocalDateTime now = LocalDateTime.now();
        if (gatewayResponse.accepted()) {
            payment.setPaymentStatus(PaymentStatus.PENDING);
            payment.setProviderOrderId(gatewayResponse.providerOrderId());
            if (tx != null) {
                tx.setTransactionStatus(PaymentTransactionStatus.PENDING);
                tx.setProviderTransactionId(gatewayResponse.providerOrderId());
                tx.setProviderResponseCode("200");
                tx.setProviderResponseMessage("Gateway order created");
                transactionRepository.save(tx);
            }
        } else {
            payment.setPaymentStatus(PaymentStatus.FAILED);
            payment.setFailedAt(now);
            payment.setFailureCode(gatewayResponse.failureCode());
            payment.setFailureReason(gatewayResponse.failureMessage());
            if (tx != null) {
                tx.setTransactionStatus(PaymentTransactionStatus.FAILED);
                tx.setProviderResponseCode(gatewayResponse.failureCode());
                tx.setProviderResponseMessage(gatewayResponse.failureMessage());
                tx.setTransactionCompletedAt(now);
                transactionRepository.save(tx);
            }
            auditService.recordAudit(
                    payment.getUser(), payment, null, PaymentAuditActionType.PAYMENT_FAILED,
                    "PAYMENT", payment.getPaymentId(), null, null,
                    gatewayResponse.failureMessage()
            );
        }

        Payment saved = paymentRepository.save(payment);

        PaymentGatewayLog log = new PaymentGatewayLog();
        log.setPayment(saved);
        log.setTransaction(tx);
        log.setPaymentProvider(saved.getPaymentProvider());
        log.setEventType(GatewayLogEventType.ORDER_CREATE_RESPONSE);
        log.setDirection(GatewayLogDirection.INCOMING);
        log.setGatewayEventId(gatewayResponse.providerOrderId());
        log.setRequestReference(tx != null ? tx.getTransactionReference() : saved.getPaymentNumber());
        log.setResponseStatusCode(gatewayResponse.httpStatusCode());
        log.setRequestPayload(gatewayResponse.sanitizedRequestPayload());
        log.setResponsePayload(gatewayResponse.sanitizedResponsePayload());
        log.setProcessingStatus(gatewayResponse.accepted() ? GatewayProcessingStatus.PROCESSED : GatewayProcessingStatus.FAILED);
        log.setErrorMessage(gatewayResponse.failureMessage());
        log.setOccurredAt(now);
        log.setProcessedAt(now);
        gatewayLogRepository.save(log);

        return saved;
    }

    private String resolveProvider(String override, PaymentMethod method) {
        if (override != null && !override.isBlank()) {
            return override.trim().toUpperCase();
        }
        if (method != null && method.getPaymentProvider() != null && !method.getPaymentProvider().isBlank()) {
            return method.getPaymentProvider().trim().toUpperCase();
        }
        return PaymentConstants.PROVIDER_RAZORPAY;
    }

    public record PreparedInitiation(Payment payment, PaymentTransaction transaction, boolean replayed) {
    }
}
