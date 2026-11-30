package com.goldenlife.backend.modules.payment.service.impl;

import com.goldenlife.backend.modules.payment.audit.PaymentAuditService;
import com.goldenlife.backend.modules.payment.constants.PaymentConstants;
import com.goldenlife.backend.modules.payment.dto.request.InitiatePaymentRequest;
import com.goldenlife.backend.modules.payment.dto.request.VerifyCheckoutCallbackRequest;
import com.goldenlife.backend.modules.payment.dto.response.PaymentPagedResponse;
import com.goldenlife.backend.modules.payment.dto.response.PaymentResponse;
import com.goldenlife.backend.modules.payment.entity.Payment;
import com.goldenlife.backend.modules.payment.entity.PaymentTransaction;
import com.goldenlife.backend.modules.payment.enums.PaymentAuditActionType;
import com.goldenlife.backend.modules.payment.enums.PaymentStatus;
import com.goldenlife.backend.modules.payment.enums.PaymentTransactionStatus;
import com.goldenlife.backend.modules.payment.enums.PaymentTransactionType;
import com.goldenlife.backend.modules.payment.exception.GatewayVerificationException;
import com.goldenlife.backend.modules.payment.exception.InvalidPaymentStateException;
import com.goldenlife.backend.modules.payment.exception.PaymentInitiationException;
import com.goldenlife.backend.modules.payment.exception.PaymentNotFoundException;
import com.goldenlife.backend.modules.payment.exception.PaymentOwnershipException;
import com.goldenlife.backend.modules.payment.gateway.PaymentGateway;
import com.goldenlife.backend.modules.payment.gateway.PaymentGatewayFactory;
import com.goldenlife.backend.modules.payment.gateway.dto.GatewayPaymentRequest;
import com.goldenlife.backend.modules.payment.gateway.dto.GatewayPaymentResponse;
import com.goldenlife.backend.modules.payment.mapper.PaymentMapper;
import com.goldenlife.backend.modules.payment.repository.PaymentRepository;
import com.goldenlife.backend.modules.payment.repository.PaymentTransactionRepository;
import com.goldenlife.backend.modules.payment.service.PaymentService;
import com.goldenlife.backend.modules.payment.validation.PaymentReferenceGenerator;
import com.goldenlife.backend.modules.payment.validation.PaymentStateValidator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final PaymentPersistenceHelper persistenceHelper;
    private final PaymentGatewayFactory gatewayFactory;
    private final PaymentStateValidator stateValidator;
    private final PaymentAuditService auditService;
    private final PaymentMapper paymentMapper;

    public PaymentServiceImpl(
            PaymentRepository paymentRepository,
            PaymentTransactionRepository transactionRepository,
            PaymentPersistenceHelper persistenceHelper,
            PaymentGatewayFactory gatewayFactory,
            PaymentStateValidator stateValidator,
            PaymentAuditService auditService,
            PaymentMapper paymentMapper
    ) {
        this.paymentRepository = paymentRepository;
        this.transactionRepository = transactionRepository;
        this.persistenceHelper = persistenceHelper;
        this.gatewayFactory = gatewayFactory;
        this.stateValidator = stateValidator;
        this.auditService = auditService;
        this.paymentMapper = paymentMapper;
    }

    @Override
    public PaymentResponse initiatePayment(Long authenticatedUserId, InitiatePaymentRequest request) {
        PaymentPersistenceHelper.PreparedInitiation prepared = persistenceHelper.preparePaymentAttempt(
                authenticatedUserId,
                request.orderId(),
                request.paymentMethodId(),
                request.providerCode(),
                request.idempotencyKey()
        );

        Payment payment = prepared.payment();
        if (prepared.replayed()) {
            return loadPaymentResponse(payment, null);
        }

        PaymentGateway gateway = gatewayFactory.getGateway(payment.getPaymentProvider());
        GatewayPaymentResponse gatewayResponse = gateway.createGatewayOrder(new GatewayPaymentRequest(
                payment.getPaymentNumber(),
                payment.getOrder().getOrderNumber(),
                payment.getPaymentAmount(),
                payment.getCurrencyCode(),
                payment.getIdempotencyKey()
        ));

        Payment updated = persistenceHelper.recordGatewayInitiationResult(
                payment.getPaymentId(),
                prepared.transaction().getTransactionId(),
                gatewayResponse
        );

        if (!gatewayResponse.accepted()) {
            throw new PaymentInitiationException(
                    gatewayResponse.failureMessage() != null
                            ? gatewayResponse.failureMessage()
                            : "Payment initiation failed at gateway"
            );
        }
        return loadPaymentResponse(updated, gatewayResponse.checkoutKeyId());
    }

    @Override
    @Transactional
    public PaymentResponse verifyCheckoutCallback(Long authenticatedUserId, VerifyCheckoutCallbackRequest request) {
        Payment payment = paymentRepository.findWithLockByPaymentId(request.paymentId())
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with id: " + request.paymentId()));
        if (!payment.getUser().getUserId().equals(authenticatedUserId)) {
            throw new PaymentOwnershipException("Payment does not belong to authenticated customer");
        }
        if (payment.getProviderOrderId() == null || !payment.getProviderOrderId().equals(request.providerOrderId())) {
            throw new GatewayVerificationException("Provider order ID does not match initiated payment");
        }
        if (stateValidator.isTerminalSuccess(payment.getPaymentStatus())) {
            return loadPaymentResponse(payment, null);
        }

        PaymentGateway gateway = gatewayFactory.getGateway(payment.getPaymentProvider());
        boolean valid = gateway.verifyCheckoutSignature(
                request.providerOrderId(),
                request.providerPaymentId(),
                request.providerSignature()
        );
        if (!valid) {
            auditService.recordAudit(
                    payment.getUser(), payment, null, PaymentAuditActionType.PAYMENT_FAILED,
                    "PAYMENT", payment.getPaymentId(), null, null,
                    "Invalid checkout callback cryptographic signature"
            );
            throw new GatewayVerificationException("Payment signature verification failed");
        }

        // Signature verified cleanly: mark AUTHORIZED awaiting final verified webhook capture confirmation
        stateValidator.validateTransition(payment.getPaymentStatus(), PaymentStatus.AUTHORIZED);
        payment.setPaymentStatus(PaymentStatus.AUTHORIZED);
        payment.setProviderPaymentId(request.providerPaymentId());
        payment.setAuthorizedAt(LocalDateTime.now());
        Payment saved = paymentRepository.save(payment);

        PaymentTransaction authTx = new PaymentTransaction();
        authTx.setPayment(saved);
        authTx.setTransactionReference(PaymentReferenceGenerator.generate("GL-TXN"));
        authTx.setProviderTransactionId(request.providerPaymentId());
        authTx.setTransactionType(PaymentTransactionType.AUTHORIZATION);
        authTx.setTransactionStatus(PaymentTransactionStatus.SUCCESS);
        authTx.setTransactionAmount(saved.getPaymentAmount());
        authTx.setCurrencyCode(saved.getCurrencyCode());
        authTx.setProviderResponseCode("SIGNATURE_VERIFIED");
        authTx.setProviderResponseMessage("Checkout callback signature verified; awaiting webhook capture");
        authTx.setTransactionCompletedAt(LocalDateTime.now());
        transactionRepository.save(authTx);

        auditService.recordAudit(
                payment.getUser(), saved, null, PaymentAuditActionType.PAYMENT_VERIFIED,
                "PAYMENT", saved.getPaymentId(), null, null,
                "Checkout callback signature verified"
        );
        return loadPaymentResponse(saved, null);
    }

    @Override
    @Transactional
    public PaymentResponse cancelPendingPayment(Long authenticatedUserId, Long paymentId) {
        Payment payment = paymentRepository.findWithLockByPaymentId(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with id: " + paymentId));
        if (!payment.getUser().getUserId().equals(authenticatedUserId)) {
            throw new PaymentOwnershipException("You do not have permission to cancel this payment");
        }
        if (payment.getPaymentStatus() != PaymentStatus.INITIATED && payment.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new InvalidPaymentStateException(
                    "Only INITIATED or PENDING payments can be cancelled; current status: " + payment.getPaymentStatus()
            );
        }
        payment.setPaymentStatus(PaymentStatus.CANCELLED);
        payment.setFailureReason("Cancelled by customer before completion");
        Payment saved = paymentRepository.save(payment);

        auditService.recordAudit(
                payment.getUser(), saved, null, PaymentAuditActionType.PAYMENT_STATUS_CHANGED,
                "PAYMENT", saved.getPaymentId(), null, null,
                "Customer cancelled pending payment"
        );
        return loadPaymentResponse(saved, null);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getCustomerPayment(Long authenticatedUserId, Long paymentId) {
        Payment payment = paymentRepository.findWithDetailsByPaymentId(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with id: " + paymentId));
        if (!payment.getUser().getUserId().equals(authenticatedUserId)) {
            throw new PaymentOwnershipException("You do not have permission to access this payment");
        }
        return loadPaymentResponse(payment, null);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getCustomerPaymentByReference(Long authenticatedUserId, String paymentNumber) {
        Payment payment = paymentRepository.findByPaymentNumberIgnoreCase(paymentNumber.trim())
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with reference: " + paymentNumber));
        if (!payment.getUser().getUserId().equals(authenticatedUserId)) {
            throw new PaymentOwnershipException("You do not have permission to access this payment");
        }
        return loadPaymentResponse(payment, null);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentPagedResponse<PaymentResponse> getCustomerPaymentHistory(Long authenticatedUserId, Pageable pageable) {
        Page<Payment> page = paymentRepository.findByUser_UserIdOrderByInitiatedAtDesc(authenticatedUserId, clamp(pageable));
        return PaymentPagedResponse.from(page.map(p -> loadPaymentResponse(p, null)));
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getAdminPayment(Long paymentId) {
        Payment payment = paymentRepository.findWithDetailsByPaymentId(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with id: " + paymentId));
        return loadPaymentResponse(payment, null);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentPagedResponse<PaymentResponse> getAdminPaymentsByStatus(PaymentStatus status, Pageable pageable) {
        Pageable bounded = clamp(pageable);
        Page<Payment> page = status != null
                ? paymentRepository.findByPaymentStatusOrderByInitiatedAtDesc(status, bounded)
                : paymentRepository.findAll(bounded);
        return PaymentPagedResponse.from(page.map(p -> loadPaymentResponse(p, null)));
    }

    private PaymentResponse loadPaymentResponse(Payment payment, String checkoutKeyId) {
        List<PaymentTransaction> transactions = transactionRepository.findByPayment_PaymentIdOrderByTransactionIdAsc(payment.getPaymentId());
        return paymentMapper.toPaymentResponse(payment, transactions, checkoutKeyId);
    }

    private Pageable clamp(Pageable pageable) {
        if (pageable == null || pageable.isUnpaged()) {
            return PageRequest.of(0, 20);
        }
        int size = Math.min(pageable.getPageSize(), PaymentConstants.MAX_PAGE_SIZE);
        return PageRequest.of(pageable.getPageNumber(), size, pageable.getSort());
    }
}
