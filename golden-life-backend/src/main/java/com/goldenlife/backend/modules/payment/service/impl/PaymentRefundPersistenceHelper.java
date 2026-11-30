package com.goldenlife.backend.modules.payment.service.impl;

import com.goldenlife.backend.modules.order.entity.OrderRefund;
import com.goldenlife.backend.modules.order.repository.OrderRefundRepository;
import com.goldenlife.backend.modules.payment.audit.PaymentAuditService;
import com.goldenlife.backend.modules.payment.entity.Payment;
import com.goldenlife.backend.modules.payment.entity.PaymentGatewayLog;
import com.goldenlife.backend.modules.payment.entity.PaymentRefund;
import com.goldenlife.backend.modules.payment.entity.PaymentRefundTransaction;
import com.goldenlife.backend.modules.payment.enums.GatewayLogDirection;
import com.goldenlife.backend.modules.payment.enums.GatewayLogEventType;
import com.goldenlife.backend.modules.payment.enums.GatewayProcessingStatus;
import com.goldenlife.backend.modules.payment.enums.PaymentAuditActionType;
import com.goldenlife.backend.modules.payment.enums.PaymentRefundMethod;
import com.goldenlife.backend.modules.payment.enums.PaymentRefundReason;
import com.goldenlife.backend.modules.payment.enums.PaymentRefundStatus;
import com.goldenlife.backend.modules.payment.enums.PaymentStatus;
import com.goldenlife.backend.modules.payment.enums.PaymentTransactionStatus;
import com.goldenlife.backend.modules.payment.exception.InvalidPaymentAmountException;
import com.goldenlife.backend.modules.payment.exception.PaymentNotFoundException;
import com.goldenlife.backend.modules.payment.exception.PaymentOwnershipException;
import com.goldenlife.backend.modules.payment.exception.RefundAmountExceededException;
import com.goldenlife.backend.modules.payment.exception.RefundNotAllowedException;
import com.goldenlife.backend.modules.payment.gateway.dto.GatewayRefundResponse;
import com.goldenlife.backend.modules.payment.repository.PaymentGatewayLogRepository;
import com.goldenlife.backend.modules.payment.repository.PaymentRefundRepository;
import com.goldenlife.backend.modules.payment.repository.PaymentRefundTransactionRepository;
import com.goldenlife.backend.modules.payment.repository.PaymentRepository;
import com.goldenlife.backend.modules.payment.validation.PaymentReferenceGenerator;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
public class PaymentRefundPersistenceHelper {

    private final PaymentRepository paymentRepository;
    private final PaymentRefundRepository refundRepository;
    private final PaymentRefundTransactionRepository refundTransactionRepository;
    private final PaymentGatewayLogRepository gatewayLogRepository;
    private final OrderRefundRepository orderRefundRepository;
    private final UserRepository userRepository;
    private final PaymentAuditService auditService;

    public PaymentRefundPersistenceHelper(
            PaymentRepository paymentRepository,
            PaymentRefundRepository refundRepository,
            PaymentRefundTransactionRepository refundTransactionRepository,
            PaymentGatewayLogRepository gatewayLogRepository,
            OrderRefundRepository orderRefundRepository,
            UserRepository userRepository,
            PaymentAuditService auditService
    ) {
        this.paymentRepository = paymentRepository;
        this.refundRepository = refundRepository;
        this.refundTransactionRepository = refundTransactionRepository;
        this.gatewayLogRepository = gatewayLogRepository;
        this.orderRefundRepository = orderRefundRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @Transactional
    public PreparedRefund prepareRefund(
            Long actorUserId,
            Long paymentId,
            BigDecimal requestedAmount,
            PaymentRefundReason reason,
            PaymentRefundMethod method,
            Long orderRefundId,
            String customerReason,
            String adminNotes,
            boolean customerInitiated
    ) {
        Payment payment = paymentRepository.findWithLockByPaymentId(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with id: " + paymentId));

        if (customerInitiated && !payment.getUser().getUserId().equals(actorUserId)) {
            throw new PaymentOwnershipException("You do not have permission to refund another customer's payment");
        }
        if (payment.getPaymentStatus() != PaymentStatus.CAPTURED
                && payment.getPaymentStatus() != PaymentStatus.PARTIALLY_REFUNDED) {
            throw new RefundNotAllowedException("Payment cannot be refunded in status: " + payment.getPaymentStatus());
        }
        if (payment.getPaymentMethod() != null && !payment.getPaymentMethod().isSupportsRefunds()) {
            throw new RefundNotAllowedException("Selected payment method does not support refunds");
        }

        BigDecimal alreadyCommitted = refundRepository.sumCommittedRefundAmountByPaymentId(paymentId);
        BigDecimal remaining = payment.getPaymentAmount().subtract(alreadyCommitted).max(BigDecimal.ZERO);

        BigDecimal refundAmount = requestedAmount != null
                ? requestedAmount.setScale(2, RoundingMode.HALF_UP)
                : remaining;

        if (refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidPaymentAmountException("Refund amount must be positive");
        }
        if (refundAmount.compareTo(remaining) > 0) {
            throw new RefundAmountExceededException(
                    "Requested refund " + refundAmount + " exceeds remaining refundable amount " + remaining
            );
        }

        if (orderRefundId != null && refundRepository.findByOrderRefund_RefundId(orderRefundId).isPresent()) {
            throw new RefundNotAllowedException("Payment refund already exists for order refund id: " + orderRefundId);
        }

        User actor = userRepository.findById(actorUserId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        OrderRefund linkedOrderRefund = orderRefundId != null
                ? orderRefundRepository.findById(orderRefundId).orElse(null)
                : null;

        LocalDateTime now = LocalDateTime.now();
        PaymentRefund refund = new PaymentRefund();
        refund.setRefundNumber(PaymentReferenceGenerator.generate("GL-PRF"));
        refund.setPayment(payment);
        refund.setOrder(payment.getOrder());
        refund.setOrderRefund(linkedOrderRefund);
        refund.setRefundReason(reason);
        refund.setRefundStatus(customerInitiated ? PaymentRefundStatus.REQUESTED : PaymentRefundStatus.APPROVED);
        refund.setRefundAmount(refundAmount);
        refund.setCurrencyCode(payment.getCurrencyCode());
        refund.setRefundMethod(method != null ? method : PaymentRefundMethod.ORIGINAL_PAYMENT_METHOD);
        refund.setRequestedBy(actor);
        refund.setReviewedBy(customerInitiated ? null : actor);
        refund.setCustomerReason(customerReason);
        refund.setAdminNotes(adminNotes);
        refund.setRequestedAt(now);
        refund.setReviewedAt(customerInitiated ? null : now);

        PaymentRefund saved = refundRepository.save(refund);

        auditService.recordAudit(
                actor, payment, saved,
                customerInitiated ? PaymentAuditActionType.REFUND_REQUESTED : PaymentAuditActionType.REFUND_APPROVED,
                "PAYMENT_REFUND", saved.getPaymentRefundId(), null, null,
                "Refund created: " + saved.getRefundNumber() + " amount=" + refundAmount
        );

        PaymentRefundTransaction refundTx = null;
        if (!customerInitiated) {
            PaymentRefundTransaction tx = new PaymentRefundTransaction();
            tx.setPaymentRefund(saved);
            tx.setTransactionReference(PaymentReferenceGenerator.generate("GL-RTX"));
            tx.setTransactionStatus(PaymentTransactionStatus.INITIATED);
            tx.setTransactionAmount(refundAmount);
            tx.setCurrencyCode(payment.getCurrencyCode());
            tx.setInitiatedAt(now);
            refundTx = refundTransactionRepository.save(tx);
        }

        return new PreparedRefund(saved, refundTx, payment.getPaymentProvider(), payment.getProviderPaymentId());
    }

    @Transactional
    public PaymentRefund recordRefundGatewayResult(
            Long paymentRefundId,
            Long refundTransactionId,
            GatewayRefundResponse gatewayResponse
    ) {
        PaymentRefund refund = refundRepository.findWithLockByPaymentRefundId(paymentRefundId)
                .orElseThrow(() -> new RefundNotAllowedException("Payment refund not found with id: " + paymentRefundId));
        PaymentRefundTransaction tx = refundTransactionId != null
                ? refundTransactionRepository.findById(refundTransactionId).orElse(null)
                : null;

        LocalDateTime now = LocalDateTime.now();
        if (gatewayResponse.accepted()) {
            refund.setRefundStatus(PaymentRefundStatus.PROCESSING);
            refund.setGatewayRefundId(gatewayResponse.gatewayRefundId());
            if (tx != null) {
                tx.setTransactionStatus(PaymentTransactionStatus.PENDING);
                tx.setGatewayTransactionId(gatewayResponse.gatewayRefundId());
                tx.setGatewayResponseCode("200");
                tx.setGatewayResponseMessage("Gateway refund accepted and awaiting webhook confirmation");
                refundTransactionRepository.save(tx);
            }
        } else {
            refund.setRefundStatus(PaymentRefundStatus.FAILED);
            if (tx != null) {
                tx.setTransactionStatus(PaymentTransactionStatus.FAILED);
                tx.setGatewayResponseCode(gatewayResponse.errorCode());
                tx.setGatewayResponseMessage(gatewayResponse.errorMessage());
                tx.setFailureReason(gatewayResponse.errorMessage());
                tx.setCompletedAt(now);
                refundTransactionRepository.save(tx);
            }
        }

        PaymentRefund saved = refundRepository.save(refund);

        PaymentGatewayLog log = new PaymentGatewayLog();
        log.setPayment(saved.getPayment());
        log.setPaymentProvider(saved.getPayment().getPaymentProvider());
        log.setEventType(GatewayLogEventType.REFUND_RESPONSE);
        log.setDirection(GatewayLogDirection.INCOMING);
        log.setGatewayEventId(gatewayResponse.gatewayRefundId());
        log.setRequestReference(saved.getRefundNumber());
        log.setResponseStatusCode(gatewayResponse.httpStatusCode());
        log.setRequestPayload(gatewayResponse.sanitizedRequestPayload());
        log.setResponsePayload(gatewayResponse.sanitizedResponsePayload());
        log.setProcessingStatus(gatewayResponse.accepted() ? GatewayProcessingStatus.PROCESSED : GatewayProcessingStatus.FAILED);
        log.setErrorMessage(gatewayResponse.errorMessage());
        log.setOccurredAt(now);
        log.setProcessedAt(now);
        gatewayLogRepository.save(log);

        return saved;
    }

    public record PreparedRefund(
            PaymentRefund refund,
            PaymentRefundTransaction refundTransaction,
            String paymentProvider,
            String providerPaymentId
    ) {
    }
}
