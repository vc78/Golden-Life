package com.goldenlife.backend.modules.payment.service.impl;

import com.goldenlife.backend.modules.order.entity.OrderRefund;
import com.goldenlife.backend.modules.order.enums.RefundStatus;
import com.goldenlife.backend.modules.order.repository.OrderRefundRepository;
import com.goldenlife.backend.modules.payment.audit.PaymentAuditService;
import com.goldenlife.backend.modules.payment.dto.response.WebhookEventResponse;
import com.goldenlife.backend.modules.payment.entity.Payment;
import com.goldenlife.backend.modules.payment.entity.PaymentRefund;
import com.goldenlife.backend.modules.payment.entity.PaymentTransaction;
import com.goldenlife.backend.modules.payment.entity.PaymentWebhookEvent;
import com.goldenlife.backend.modules.payment.enums.PaymentAuditActionType;
import com.goldenlife.backend.modules.payment.enums.PaymentRefundStatus;
import com.goldenlife.backend.modules.payment.enums.PaymentStatus;
import com.goldenlife.backend.modules.payment.enums.PaymentTransactionStatus;
import com.goldenlife.backend.modules.payment.enums.PaymentTransactionType;
import com.goldenlife.backend.modules.payment.enums.WebhookProcessingStatus;
import com.goldenlife.backend.modules.payment.exception.InvalidPaymentAmountException;
import com.goldenlife.backend.modules.payment.exception.PaymentNotFoundException;
import com.goldenlife.backend.modules.payment.gateway.PaymentGateway;
import com.goldenlife.backend.modules.payment.gateway.PaymentGatewayFactory;
import com.goldenlife.backend.modules.payment.gateway.dto.ParsedWebhookEvent;
import com.goldenlife.backend.modules.payment.integration.OrderStatusCallbackService;
import com.goldenlife.backend.modules.payment.mapper.PaymentMapper;
import com.goldenlife.backend.modules.payment.repository.PaymentRefundRepository;
import com.goldenlife.backend.modules.payment.repository.PaymentRepository;
import com.goldenlife.backend.modules.payment.repository.PaymentTransactionRepository;
import com.goldenlife.backend.modules.payment.repository.PaymentWebhookEventRepository;
import com.goldenlife.backend.modules.payment.service.PaymentWebhookService;
import com.goldenlife.backend.modules.payment.validation.PaymentPayloadSanitizer;
import com.goldenlife.backend.modules.payment.validation.PaymentReferenceGenerator;
import com.goldenlife.backend.modules.payment.validation.PaymentStateValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentWebhookServiceImpl implements PaymentWebhookService {

    private final PaymentGatewayFactory gatewayFactory;
    private final PaymentWebhookEventRepository webhookEventRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final PaymentRefundRepository refundRepository;
    private final OrderRefundRepository orderRefundRepository;
    private final OrderStatusCallbackService orderCallbackService;
    private final PaymentStateValidator stateValidator;
    private final PaymentPayloadSanitizer payloadSanitizer;
    private final PaymentAuditService auditService;
    private final PaymentMapper paymentMapper;

    public PaymentWebhookServiceImpl(
            PaymentGatewayFactory gatewayFactory,
            PaymentWebhookEventRepository webhookEventRepository,
            PaymentRepository paymentRepository,
            PaymentTransactionRepository transactionRepository,
            PaymentRefundRepository refundRepository,
            OrderRefundRepository orderRefundRepository,
            OrderStatusCallbackService orderCallbackService,
            PaymentStateValidator stateValidator,
            PaymentPayloadSanitizer payloadSanitizer,
            PaymentAuditService auditService,
            PaymentMapper paymentMapper
    ) {
        this.gatewayFactory = gatewayFactory;
        this.webhookEventRepository = webhookEventRepository;
        this.paymentRepository = paymentRepository;
        this.transactionRepository = transactionRepository;
        this.refundRepository = refundRepository;
        this.orderRefundRepository = orderRefundRepository;
        this.orderCallbackService = orderCallbackService;
        this.stateValidator = stateValidator;
        this.payloadSanitizer = payloadSanitizer;
        this.auditService = auditService;
        this.paymentMapper = paymentMapper;
    }

    @Override
    @Transactional
    public WebhookEventResponse processWebhook(
            String provider,
            String rawPayload,
            String signatureHeader,
            String eventIdHeader,
            String timestampHeader
    ) {
        PaymentGateway gateway = gatewayFactory.getGateway(provider);
        ParsedWebhookEvent parsed = gateway.verifyAndParseWebhook(rawPayload, signatureHeader, eventIdHeader, timestampHeader);

        // Idempotent deduplication check
        var existingOpt = webhookEventRepository.findByPaymentProviderIgnoreCaseAndProviderEventId(
                parsed.providerCode(),
                parsed.providerEventId()
        );
        if (existingOpt.isPresent()) {
            PaymentWebhookEvent existing = existingOpt.get();
            if (existing.getProcessingStatus() == WebhookProcessingStatus.PROCESSED
                    || existing.getProcessingStatus() == WebhookProcessingStatus.IGNORED) {
                return paymentMapper.toWebhookResponse(existing, true);
            }
        }

        LocalDateTime now = LocalDateTime.now();
        PaymentWebhookEvent event = existingOpt.orElseGet(PaymentWebhookEvent::new);
        event.setPaymentProvider(parsed.providerCode());
        event.setProviderEventId(parsed.providerEventId());
        event.setEventType(parsed.eventType());
        event.setSignatureVerified(true);
        event.setProcessingStatus(WebhookProcessingStatus.PROCESSING);
        event.setPayload(payloadSanitizer.sanitizeJsonString(rawPayload));
        event.setProcessingAttempts((short) (event.getProcessingAttempts() + 1));
        event.setReceivedAt(event.getReceivedAt() != null ? event.getReceivedAt() : now);
        event = webhookEventRepository.save(event);

        try {
            handleVerifiedEvent(event, parsed, now);
            event.setProcessingStatus(
                    event.getProcessingStatus() == WebhookProcessingStatus.IGNORED
                            ? WebhookProcessingStatus.IGNORED
                            : WebhookProcessingStatus.PROCESSED
            );
            event.setProcessedAt(now);
            event.setErrorMessage(null);
            return paymentMapper.toWebhookResponse(webhookEventRepository.save(event), false);
        } catch (RuntimeException ex) {
            event.setProcessingStatus(WebhookProcessingStatus.FAILED);
            event.setErrorMessage(ex.getMessage());
            webhookEventRepository.save(event);
            throw ex;
        }
    }

    private void handleVerifiedEvent(PaymentWebhookEvent event, ParsedWebhookEvent parsed, LocalDateTime now) {
        String eventType = parsed.eventType().toLowerCase();
        if (eventType.contains("refund")) {
            handleRefundWebhook(event, parsed, now);
            return;
        }

        Payment payment = resolveLockedPayment(parsed);
        event.setPayment(payment);

        if ("payment.captured".equals(eventType) || "order.paid".equals(eventType)) {
            if (parsed.amount().compareTo(payment.getPaymentAmount()) != 0
                    || (parsed.currencyCode() != null && !parsed.currencyCode().equalsIgnoreCase(payment.getCurrencyCode()))) {
                throw new InvalidPaymentAmountException(
                        "Webhook payment amount/currency mismatch for payment " + payment.getPaymentNumber()
                );
            }
            if (stateValidator.isTerminalSuccess(payment.getPaymentStatus())) {
                return;
            }
            stateValidator.validateTransition(payment.getPaymentStatus(), PaymentStatus.CAPTURED);
            payment.setPaymentStatus(PaymentStatus.CAPTURED);
            if (parsed.providerPaymentId() != null) {
                payment.setProviderPaymentId(parsed.providerPaymentId());
            }
            payment.setCapturedAt(now);
            paymentRepository.save(payment);

            PaymentTransaction tx = recordTransactionIfAbsent(
                    payment, parsed.providerPaymentId(), PaymentTransactionType.CAPTURE,
                    PaymentTransactionStatus.SUCCESS, "200", "Verified payment captured via webhook", now
            );
            event.setTransaction(tx);

            orderCallbackService.notifyVerifiedCapture(
                    payment.getOrder(), payment.getPaymentId(), payment.getPaymentNumber(), payment.getPaymentAmount()
            );

            auditService.recordAudit(
                    payment.getUser(), payment, null, PaymentAuditActionType.PAYMENT_CAPTURED,
                    "PAYMENT", payment.getPaymentId(), null, null,
                    "Payment captured via verified webhook " + parsed.providerEventId()
            );
        } else if ("payment.failed".equals(eventType)) {
            if (stateValidator.isTerminalSuccess(payment.getPaymentStatus())) {
                // Critical invariant: late failure events must never downgrade a captured payment
                event.setProcessingStatus(WebhookProcessingStatus.IGNORED);
                return;
            }
            if (payment.getPaymentStatus() != PaymentStatus.FAILED) {
                stateValidator.validateTransition(payment.getPaymentStatus(), PaymentStatus.FAILED);
                payment.setPaymentStatus(PaymentStatus.FAILED);
                payment.setFailedAt(now);
                payment.setFailureCode(parsed.failureCode());
                payment.setFailureReason(parsed.failureReason());
                paymentRepository.save(payment);
            }
            PaymentTransaction tx = recordTransactionIfAbsent(
                    payment, parsed.providerPaymentId(), PaymentTransactionType.CAPTURE,
                    PaymentTransactionStatus.FAILED, parsed.failureCode(), parsed.failureReason(), now
            );
            event.setTransaction(tx);

            auditService.recordAudit(
                    payment.getUser(), payment, null, PaymentAuditActionType.PAYMENT_FAILED,
                    "PAYMENT", payment.getPaymentId(), null, null,
                    "Payment failure reported via verified webhook " + parsed.providerEventId()
            );
        } else {
            event.setProcessingStatus(WebhookProcessingStatus.IGNORED);
        }
    }

    private void handleRefundWebhook(PaymentWebhookEvent event, ParsedWebhookEvent parsed, LocalDateTime now) {
        if (parsed.providerRefundId() == null) {
            event.setProcessingStatus(WebhookProcessingStatus.IGNORED);
            return;
        }
        PaymentRefund refund = refundRepository.findByGatewayRefundId(parsed.providerRefundId())
                .orElseThrow(() -> new PaymentNotFoundException("Refund not found for gateway id: " + parsed.providerRefundId()));
        Payment payment = paymentRepository.findWithLockByPaymentId(refund.getPayment().getPaymentId())
                .orElseThrow(() -> new PaymentNotFoundException("Parent payment not found"));
        event.setPayment(payment);

        if (parsed.eventType().toLowerCase().contains("processed") || parsed.eventType().toLowerCase().contains("succeeded")) {
            if (refund.getRefundStatus() == PaymentRefundStatus.PROCESSED) {
                return;
            }
            refund.setRefundStatus(PaymentRefundStatus.PROCESSED);
            refund.setProcessedAt(now);
            refundRepository.save(refund);

            List<PaymentRefund> allRefunds = refundRepository.findByPayment_PaymentIdOrderByPaymentRefundIdDesc(payment.getPaymentId());
            BigDecimal totalProcessed = allRefunds.stream()
                    .filter(r -> r.getRefundStatus() == PaymentRefundStatus.PROCESSED)
                    .map(PaymentRefund::getRefundAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            PaymentStatus targetPaymentStatus = totalProcessed.compareTo(payment.getPaymentAmount()) >= 0
                    ? PaymentStatus.REFUNDED
                    : PaymentStatus.PARTIALLY_REFUNDED;
            payment.setPaymentStatus(targetPaymentStatus);
            paymentRepository.save(payment);

            OrderRefund orderRefund = refund.getOrderRefund();
            if (orderRefund != null) {
                orderRefund.setRefundStatus(RefundStatus.PROCESSED);
                orderRefund.setProcessedAt(now);
                orderRefundRepository.save(orderRefund);
            }

            orderCallbackService.notifyVerifiedRefund(payment.getOrder(), payment.getPaymentId(), refund.getRefundAmount());
            auditService.recordAudit(
                    payment.getUser(), payment, refund, PaymentAuditActionType.REFUND_PROCESSED,
                    "PAYMENT_REFUND", refund.getPaymentRefundId(), null, null,
                    "Refund settled via verified webhook " + parsed.providerEventId()
            );
        } else if (parsed.eventType().toLowerCase().contains("failed")) {
            refund.setRefundStatus(PaymentRefundStatus.FAILED);
            refundRepository.save(refund);
            OrderRefund orderRefund = refund.getOrderRefund();
            if (orderRefund != null) {
                orderRefund.setRefundStatus(RefundStatus.FAILED);
                orderRefund.setFailureReason(parsed.failureReason());
                orderRefundRepository.save(orderRefund);
            }
        }
    }

    private Payment resolveLockedPayment(ParsedWebhookEvent parsed) {
        if (parsed.providerOrderId() != null) {
            var byOrder = paymentRepository.findWithLockByProviderOrderId(parsed.providerOrderId());
            if (byOrder.isPresent()) {
                return byOrder.get();
            }
        }
        if (parsed.providerPaymentId() != null) {
            var byPay = paymentRepository.findWithLockByProviderPaymentId(parsed.providerPaymentId());
            if (byPay.isPresent()) {
                return byPay.get();
            }
        }
        throw new PaymentNotFoundException("No matching payment found for webhook event " + parsed.providerEventId());
    }

    private PaymentTransaction recordTransactionIfAbsent(
            Payment payment,
            String providerTxId,
            PaymentTransactionType type,
            PaymentTransactionStatus status,
            String code,
            String message,
            LocalDateTime now
    ) {
        if (providerTxId != null) {
            var existing = transactionRepository.findByProviderTransactionId(providerTxId);
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        PaymentTransaction tx = new PaymentTransaction();
        tx.setPayment(payment);
        tx.setTransactionReference(PaymentReferenceGenerator.generate("GL-TXN"));
        tx.setProviderTransactionId(providerTxId);
        tx.setTransactionType(type);
        tx.setTransactionStatus(status);
        tx.setTransactionAmount(payment.getPaymentAmount());
        tx.setCurrencyCode(payment.getCurrencyCode());
        tx.setProviderResponseCode(code);
        tx.setProviderResponseMessage(message);
        tx.setTransactionStartedAt(now);
        tx.setTransactionCompletedAt(now);
        return transactionRepository.save(tx);
    }
}
