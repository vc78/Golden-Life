package com.goldenlife.backend.modules.payment;

import com.goldenlife.backend.modules.order.entity.OrderEntity;
import com.goldenlife.backend.modules.order.entity.OrderRefund;
import com.goldenlife.backend.modules.order.enums.OrderStatus;
import com.goldenlife.backend.modules.order.enums.OrderType;
import com.goldenlife.backend.modules.order.repository.OrderEntityRepository;
import com.goldenlife.backend.modules.order.repository.OrderRefundRepository;
import com.goldenlife.backend.modules.payment.audit.PaymentAuditService;
import com.goldenlife.backend.modules.payment.dto.request.AdminRefundRequest;
import com.goldenlife.backend.modules.payment.dto.request.GatewaySettlementRecord;
import com.goldenlife.backend.modules.payment.dto.request.InitiatePaymentRequest;
import com.goldenlife.backend.modules.payment.dto.request.ReconciliationRequest;
import com.goldenlife.backend.modules.payment.dto.request.VerifyCheckoutCallbackRequest;
import com.goldenlife.backend.modules.payment.dto.response.PaymentRefundResponse;
import com.goldenlife.backend.modules.payment.dto.response.PaymentResponse;
import com.goldenlife.backend.modules.payment.dto.response.ReconciliationResponse;
import com.goldenlife.backend.modules.payment.dto.response.WebhookEventResponse;
import com.goldenlife.backend.modules.payment.entity.Payment;
import com.goldenlife.backend.modules.payment.entity.PaymentReconciliation;
import com.goldenlife.backend.modules.payment.entity.PaymentReconciliationItem;
import com.goldenlife.backend.modules.payment.entity.PaymentRefund;
import com.goldenlife.backend.modules.payment.entity.PaymentRefundTransaction;
import com.goldenlife.backend.modules.payment.entity.PaymentTransaction;
import com.goldenlife.backend.modules.payment.entity.PaymentWebhookEvent;
import com.goldenlife.backend.modules.payment.enums.PaymentRefundMethod;
import com.goldenlife.backend.modules.payment.enums.PaymentRefundReason;
import com.goldenlife.backend.modules.payment.enums.PaymentRefundStatus;
import com.goldenlife.backend.modules.payment.enums.PaymentStatus;
import com.goldenlife.backend.modules.payment.enums.ReconciliationMatchStatus;
import com.goldenlife.backend.modules.payment.enums.ReconciliationStatus;
import com.goldenlife.backend.modules.payment.enums.ReconciliationType;
import com.goldenlife.backend.modules.payment.enums.WebhookProcessingStatus;
import com.goldenlife.backend.modules.payment.exception.GatewayVerificationException;
import com.goldenlife.backend.modules.payment.exception.InvalidPaymentAmountException;
import com.goldenlife.backend.modules.payment.exception.InvalidPaymentStateException;
import com.goldenlife.backend.modules.payment.exception.PaymentAlreadyCompletedException;
import com.goldenlife.backend.modules.payment.exception.PaymentInitiationException;
import com.goldenlife.backend.modules.payment.exception.PaymentOwnershipException;
import com.goldenlife.backend.modules.payment.exception.RefundAmountExceededException;
import com.goldenlife.backend.modules.payment.exception.WebhookSignatureException;
import com.goldenlife.backend.modules.payment.gateway.PaymentGateway;
import com.goldenlife.backend.modules.payment.gateway.PaymentGatewayFactory;
import com.goldenlife.backend.modules.payment.gateway.dto.GatewayPaymentRequest;
import com.goldenlife.backend.modules.payment.gateway.dto.GatewayPaymentResponse;
import com.goldenlife.backend.modules.payment.gateway.dto.GatewayRefundResponse;
import com.goldenlife.backend.modules.payment.gateway.provider.RazorpayPaymentGateway;
import com.goldenlife.backend.modules.payment.integration.OrderStatusCallbackService;
import com.goldenlife.backend.modules.payment.mapper.PaymentMapper;
import com.goldenlife.backend.modules.payment.repository.PaymentGatewayLogRepository;
import com.goldenlife.backend.modules.payment.repository.PaymentMethodRepository;
import com.goldenlife.backend.modules.payment.repository.PaymentReconciliationItemRepository;
import com.goldenlife.backend.modules.payment.repository.PaymentReconciliationRepository;
import com.goldenlife.backend.modules.payment.repository.PaymentRefundRepository;
import com.goldenlife.backend.modules.payment.repository.PaymentRefundTransactionRepository;
import com.goldenlife.backend.modules.payment.repository.PaymentRepository;
import com.goldenlife.backend.modules.payment.repository.PaymentTransactionRepository;
import com.goldenlife.backend.modules.payment.repository.PaymentWebhookEventRepository;
import com.goldenlife.backend.modules.payment.service.impl.PaymentPersistenceHelper;
import com.goldenlife.backend.modules.payment.service.impl.PaymentReconciliationServiceImpl;
import com.goldenlife.backend.modules.payment.service.impl.PaymentRefundPersistenceHelper;
import com.goldenlife.backend.modules.payment.service.impl.PaymentRefundServiceImpl;
import com.goldenlife.backend.modules.payment.service.impl.PaymentServiceImpl;
import com.goldenlife.backend.modules.payment.service.impl.PaymentWebhookServiceImpl;
import com.goldenlife.backend.modules.payment.validation.PaymentPayloadSanitizer;
import com.goldenlife.backend.modules.payment.validation.PaymentStateValidator;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentUnitTests {

    private ObjectMapper objectMapper;
    private PaymentPayloadSanitizer payloadSanitizer;
    private PaymentStateValidator stateValidator;
    private PaymentMapper paymentMapper;

    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private PaymentMethodRepository methodRepository;
    @Mock
    private PaymentTransactionRepository transactionRepository;
    @Mock
    private PaymentRefundRepository refundRepository;
    @Mock
    private PaymentRefundTransactionRepository refundTransactionRepository;
    @Mock
    private PaymentGatewayLogRepository gatewayLogRepository;
    @Mock
    private PaymentWebhookEventRepository webhookEventRepository;
    @Mock
    private PaymentReconciliationRepository reconciliationRepository;
    @Mock
    private PaymentReconciliationItemRepository reconciliationItemRepository;
    @Mock
    private OrderEntityRepository orderRepository;
    @Mock
    private OrderRefundRepository orderRefundRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private PaymentAuditService auditService;
    @Mock
    private OrderStatusCallbackService orderCallbackService;
    @Mock
    private HttpClient mockHttpClient;
    @Mock
    private PaymentGateway mockGateway;

    private RazorpayPaymentGateway unconfiguredGateway;
    private RazorpayPaymentGateway configuredGateway;
    private PaymentPersistenceHelper persistenceHelper;
    private PaymentRefundPersistenceHelper refundPersistenceHelper;
    private PaymentServiceImpl paymentService;
    private PaymentWebhookServiceImpl webhookService;
    private PaymentRefundServiceImpl refundService;
    private PaymentReconciliationServiceImpl reconciliationService;

    private static final String TEST_KEY_SECRET = "rzp_test_secret_abc";
    private static final String TEST_WEBHOOK_SECRET = "whsec_goldenlife_test";

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        payloadSanitizer = new PaymentPayloadSanitizer(objectMapper);
        stateValidator = new PaymentStateValidator();
        paymentMapper = new PaymentMapper();

        unconfiguredGateway = new RazorpayPaymentGateway(objectMapper, payloadSanitizer, mockHttpClient, "", "", "", "https://api.razorpay.com/v1");
        configuredGateway = new RazorpayPaymentGateway(objectMapper, payloadSanitizer, mockHttpClient, "rzp_test_key", TEST_KEY_SECRET, TEST_WEBHOOK_SECRET, "https://api.razorpay.com/v1");

        PaymentGatewayFactory gatewayFactory = new PaymentGatewayFactory(List.of(configuredGateway));
        persistenceHelper = new PaymentPersistenceHelper(
                paymentRepository, methodRepository, transactionRepository, gatewayLogRepository,
                orderRepository, userRepository, auditService
        );
        refundPersistenceHelper = new PaymentRefundPersistenceHelper(
                paymentRepository, refundRepository, refundTransactionRepository, gatewayLogRepository,
                orderRefundRepository, userRepository, auditService
        );
        paymentService = new PaymentServiceImpl(
                paymentRepository, transactionRepository, persistenceHelper, gatewayFactory, stateValidator, auditService, paymentMapper
        );
        webhookService = new PaymentWebhookServiceImpl(
                gatewayFactory, webhookEventRepository, paymentRepository, transactionRepository,
                refundRepository, orderRefundRepository, orderCallbackService, stateValidator, payloadSanitizer, auditService, paymentMapper
        );
        refundService = new PaymentRefundServiceImpl(
                refundRepository, paymentRepository, refundPersistenceHelper, gatewayFactory, paymentMapper
        );
        reconciliationService = new PaymentReconciliationServiceImpl(
                paymentRepository, reconciliationRepository, reconciliationItemRepository, userRepository, auditService, paymentMapper
        );
    }

    @Test
    @DisplayName("Gateway: never fakes success when unconfigured and handles malformed HTTP responses")
    @SuppressWarnings("unchecked")
    void gatewayUnconfiguredAndMalformedResponse() throws Exception {
        assertFalse(unconfiguredGateway.isConfigured());
        GatewayPaymentResponse unconf = unconfiguredGateway.createGatewayOrder(new GatewayPaymentRequest(
                "GL-PAY-1", "GL-ORD-1", new BigDecimal("100.00"), "INR", "idem-1"
        ));
        assertFalse(unconf.accepted());
        assertEquals("GATEWAY_NOT_CONFIGURED", unconf.failureCode());

        HttpResponse<String> malformedResp = mock(HttpResponse.class);
        when(malformedResp.statusCode()).thenReturn(200);
        when(malformedResp.body()).thenReturn("{\"status\":\"ok_without_order_id\"}");
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(malformedResp);

        GatewayPaymentResponse malformed = configuredGateway.createGatewayOrder(new GatewayPaymentRequest(
                "GL-PAY-2", "GL-ORD-2", new BigDecimal("200.00"), "INR", "idem-2"
        ));
        assertFalse(malformed.accepted());
        assertEquals("MALFORMED_RESPONSE", malformed.failureCode());
    }

    @Test
    @DisplayName("Initiation: blocks cross-customer payment, already-paid order, and unconfigured gateway; enforces checkout signature")
    @SuppressWarnings("unchecked")
    void initiationValidationOwnershipAndCallbackSignature() throws Exception {
        User owner = mockUser(1L);
        OrderEntity order = mockOrder(10L, "GL-ORD-10", owner, OrderStatus.PENDING_CONFIRMATION, OrderType.MEMBERSHIP, new BigDecimal("999.00"));

        when(paymentRepository.findByIdempotencyKey(anyString())).thenReturn(Optional.empty());
        when(orderRepository.findWithUserByOrderId(10L)).thenReturn(Optional.of(order));

        // Cross-customer initiation rejected
        assertThrows(PaymentOwnershipException.class, () -> paymentService.initiatePayment(
                2L, new InitiatePaymentRequest(10L, null, "RAZORPAY", "k1")
        ));

        // Already captured order rejected
        when(paymentRepository.existsByOrder_OrderIdAndPaymentStatusIn(eq(10L), anyList())).thenReturn(true);
        assertThrows(PaymentAlreadyCompletedException.class, () -> paymentService.initiatePayment(
                1L, new InitiatePaymentRequest(10L, null, "RAZORPAY", "k2")
        ));

        // Successful Razorpay order creation + signature check
        when(paymentRepository.existsByOrder_OrderIdAndPaymentStatusIn(eq(10L), anyList())).thenReturn(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> {
            Payment p = inv.getArgument(0);
            if (p.getPaymentId() == null) {
                ReflectionTestUtils.setField(p, "paymentId", 500L);
            }
            return p;
        });
        when(transactionRepository.save(any(PaymentTransaction.class))).thenAnswer(inv -> {
            PaymentTransaction tx = inv.getArgument(0);
            if (tx.getTransactionId() == null) {
                ReflectionTestUtils.setField(tx, "transactionId", 600L);
            }
            return tx;
        });

        HttpResponse<String> okResp = mock(HttpResponse.class);
        when(okResp.statusCode()).thenReturn(200);
        when(okResp.body()).thenReturn("{\"id\":\"order_rzp_123\",\"amount\":99900,\"currency\":\"INR\"}");
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(okResp);

        Payment stored = new Payment();
        ReflectionTestUtils.setField(stored, "paymentId", 500L);
        stored.setPaymentNumber("GL-PAY-500");
        stored.setOrder(order);
        stored.setUser(owner);
        stored.setPaymentProvider("RAZORPAY");
        stored.setPaymentAmount(new BigDecimal("999.00"));
        stored.setCurrencyCode("INR");
        stored.setPaymentStatus(PaymentStatus.INITIATED);
        when(paymentRepository.findWithLockByPaymentId(500L)).thenReturn(Optional.of(stored));
        when(transactionRepository.findById(600L)).thenReturn(Optional.of(new PaymentTransaction()));

        PaymentResponse initiated = paymentService.initiatePayment(1L, new InitiatePaymentRequest(10L, null, "RAZORPAY", "k3"));
        assertEquals(PaymentStatus.PENDING, initiated.paymentStatus());
        assertEquals("order_rzp_123", initiated.providerOrderId());

        // Invalid signature rejected; valid HMAC marks AUTHORIZED (never auto-CAPTURED)
        assertThrows(GatewayVerificationException.class, () -> paymentService.verifyCheckoutCallback(
                1L, new VerifyCheckoutCallbackRequest(500L, "order_rzp_123", "pay_rzp_999", "bad_sig")
        ));

        String validSig = RazorpayPaymentGateway.hmacSha256Hex("order_rzp_123|pay_rzp_999", TEST_KEY_SECRET);
        PaymentResponse verified = paymentService.verifyCheckoutCallback(
                1L, new VerifyCheckoutCallbackRequest(500L, "order_rzp_123", "pay_rzp_999", validSig)
        );
        assertEquals(PaymentStatus.AUTHORIZED, verified.paymentStatus());
    }

    @Test
    @DisplayName("Webhook: rejects invalid signature/replay, deduplicates events, detects amount mismatch, never downgrades CAPTURED")
    void webhookSecurityIdempotencyAndOutOfOrderGuard() {
        User owner = mockUser(1L);
        OrderEntity order = mockOrder(10L, "GL-ORD-10", owner, OrderStatus.PENDING_CONFIRMATION, OrderType.PRODUCT, new BigDecimal("500.00"));

        Payment payment = new Payment();
        ReflectionTestUtils.setField(payment, "paymentId", 50L);
        payment.setPaymentNumber("GL-PAY-50");
        payment.setOrder(order);
        payment.setUser(owner);
        payment.setPaymentProvider("RAZORPAY");
        payment.setPaymentStatus(PaymentStatus.PENDING);
        payment.setPaymentAmount(new BigDecimal("500.00"));
        payment.setCurrencyCode("INR");
        payment.setProviderOrderId("order_rzp_50");

        long nowEpoch = Instant.now().getEpochSecond();
        String capturePayload = """
                {
                  "event":"payment.captured",
                  "created_at":%d,
                  "payload":{"payment":{"entity":{"id":"pay_rzp_50","order_id":"order_rzp_50","amount":50000,"currency":"INR","card":{"number":"411111"}}}}
                }""".formatted(nowEpoch);
        String validSig = RazorpayPaymentGateway.hmacSha256Hex(capturePayload, TEST_WEBHOOK_SECRET);

        // 1. Invalid signature -> 401 exception
        assertThrows(WebhookSignatureException.class, () -> webhookService.processWebhook(
                "RAZORPAY", capturePayload, "tampered", "evt_1", String.valueOf(nowEpoch)
        ));

        // 2. Expired replay timestamp -> rejected
        long staleEpoch = nowEpoch - 1000L;
        assertThrows(WebhookSignatureException.class, () -> webhookService.processWebhook(
                "RAZORPAY", capturePayload, validSig, "evt_1", String.valueOf(staleEpoch)
        ));

        // 3. Valid capture -> CAPTURED + callback + sanitized payload saved (card number redacted)
        when(webhookEventRepository.findByPaymentProviderIgnoreCaseAndProviderEventId("RAZORPAY", "evt_1"))
                .thenReturn(Optional.empty());
        when(webhookEventRepository.save(any(PaymentWebhookEvent.class))).thenAnswer(inv -> {
            PaymentWebhookEvent ev = inv.getArgument(0);
            if (ev.getWebhookEventId() == null) {
                ReflectionTestUtils.setField(ev, "webhookEventId", 700L);
            }
            return ev;
        });
        when(paymentRepository.findWithLockByProviderOrderId("order_rzp_50")).thenReturn(Optional.of(payment));
        when(transactionRepository.save(any(PaymentTransaction.class))).thenAnswer(inv -> inv.getArgument(0));

        WebhookEventResponse captured = webhookService.processWebhook(
                "RAZORPAY", capturePayload, validSig, "evt_1", String.valueOf(nowEpoch)
        );
        assertEquals(WebhookProcessingStatus.PROCESSED, captured.processingStatus());
        assertFalse(captured.duplicateEvent());
        assertEquals(PaymentStatus.CAPTURED, payment.getPaymentStatus());
        verify(orderCallbackService).notifyVerifiedCapture(eq(order), eq(50L), eq("GL-PAY-50"), eq(new BigDecimal("500.00")));

        // Verify redaction strips card details
        String redacted = payloadSanitizer.sanitizeJsonString(capturePayload);
        assertFalse(redacted.contains("411111"));
        assertTrue(redacted.contains("[REDACTED]"));

        // 4. Duplicate event returns duplicateEvent=true idempotently
        PaymentWebhookEvent processedEvent = new PaymentWebhookEvent();
        ReflectionTestUtils.setField(processedEvent, "webhookEventId", 700L);
        processedEvent.setPaymentProvider("RAZORPAY");
        processedEvent.setProviderEventId("evt_1");
        processedEvent.setProcessingStatus(WebhookProcessingStatus.PROCESSED);
        when(webhookEventRepository.findByPaymentProviderIgnoreCaseAndProviderEventId("RAZORPAY", "evt_1"))
                .thenReturn(Optional.of(processedEvent));

        WebhookEventResponse replay = webhookService.processWebhook(
                "RAZORPAY", capturePayload, validSig, "evt_1", String.valueOf(nowEpoch)
        );
        assertTrue(replay.duplicateEvent());

        // 5. Late payment.failed webhook MUST NOT downgrade CAPTURED -> FAILED
        String lateFailPayload = """
                {
                  "event":"payment.failed",
                  "created_at":%d,
                  "payload":{"payment":{"entity":{"id":"pay_rzp_50","order_id":"order_rzp_50","error_code":"BAD_REQ","error_description":"Late timeout"}}}
                }""".formatted(nowEpoch);
        String failSig = RazorpayPaymentGateway.hmacSha256Hex(lateFailPayload, TEST_WEBHOOK_SECRET);
        when(webhookEventRepository.findByPaymentProviderIgnoreCaseAndProviderEventId("RAZORPAY", "evt_fail_late"))
                .thenReturn(Optional.empty());

        WebhookEventResponse ignoredFail = webhookService.processWebhook(
                "RAZORPAY", lateFailPayload, failSig, "evt_fail_late", String.valueOf(nowEpoch)
        );
        assertEquals(WebhookProcessingStatus.IGNORED, ignoredFail.processingStatus());
        assertEquals(PaymentStatus.CAPTURED, payment.getPaymentStatus());

        // 6. Mismatched amount rejected
        payment.setPaymentStatus(PaymentStatus.PENDING);
        String wrongAmtPayload = """
                {
                  "event":"payment.captured",
                  "created_at":%d,
                  "payload":{"payment":{"entity":{"id":"pay_rzp_50","order_id":"order_rzp_50","amount":100,"currency":"INR"}}}
                }""".formatted(nowEpoch);
        String wrongSig = RazorpayPaymentGateway.hmacSha256Hex(wrongAmtPayload, TEST_WEBHOOK_SECRET);
        when(webhookEventRepository.findByPaymentProviderIgnoreCaseAndProviderEventId("RAZORPAY", "evt_bad_amt"))
                .thenReturn(Optional.empty());

        assertThrows(InvalidPaymentAmountException.class, () -> webhookService.processWebhook(
                "RAZORPAY", wrongAmtPayload, wrongSig, "evt_bad_amt", String.valueOf(nowEpoch)
        ));
    }

    @Test
    @DisplayName("Refunds: prevents exceeding captured amount, handles gateway refund execution, settles on refund webhook")
    @SuppressWarnings("unchecked")
    void refundsAndRefundWebhookLifecycle() throws Exception {
        User admin = mockUser(99L);
        OrderEntity order = mockOrder(10L, "GL-ORD-10", admin, OrderStatus.CONFIRMED, OrderType.PRODUCT, new BigDecimal("500.00"));

        Payment payment = new Payment();
        ReflectionTestUtils.setField(payment, "paymentId", 50L);
        payment.setPaymentNumber("GL-PAY-50");
        payment.setOrder(order);
        payment.setUser(admin);
        payment.setPaymentProvider("RAZORPAY");
        payment.setPaymentStatus(PaymentStatus.CAPTURED);
        payment.setPaymentAmount(new BigDecimal("500.00"));
        payment.setCurrencyCode("INR");
        payment.setProviderPaymentId("pay_rzp_50");

        when(paymentRepository.findWithLockByPaymentId(50L)).thenReturn(Optional.of(payment));
        when(refundRepository.sumCommittedRefundAmountByPaymentId(50L)).thenReturn(new BigDecimal("300.00"));

        // 250 exceeds remaining 200
        assertThrows(RefundAmountExceededException.class, () -> refundService.initiateAdminRefund(
                99L, 50L, new AdminRefundRequest(new BigDecimal("250.00"), PaymentRefundReason.PRODUCT_RETURN, PaymentRefundMethod.ORIGINAL_PAYMENT_METHOD, null, "Partial")
        ));

        // Partial 200 succeeds -> PROCESSING awaiting webhook
        when(userRepository.findById(99L)).thenReturn(Optional.of(admin));
        when(refundRepository.save(any(PaymentRefund.class))).thenAnswer(inv -> {
            PaymentRefund r = inv.getArgument(0);
            if (r.getPaymentRefundId() == null) {
                ReflectionTestUtils.setField(r, "paymentRefundId", 88L);
            }
            return r;
        });
        when(refundTransactionRepository.save(any(PaymentRefundTransaction.class))).thenAnswer(inv -> {
            PaymentRefundTransaction tx = inv.getArgument(0);
            if (tx.getRefundTransactionId() == null) {
                ReflectionTestUtils.setField(tx, "refundTransactionId", 89L);
            }
            return tx;
        });

        HttpResponse<String> refResp = mock(HttpResponse.class);
        when(refResp.statusCode()).thenReturn(200);
        when(refResp.body()).thenReturn("{\"id\":\"rfnd_rzp_88\",\"status\":\"processed\"}");
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(refResp);

        PaymentRefund storedRefund = new PaymentRefund();
        ReflectionTestUtils.setField(storedRefund, "paymentRefundId", 88L);
        storedRefund.setRefundNumber("GL-PRF-88");
        storedRefund.setPayment(payment);
        storedRefund.setOrder(order);
        storedRefund.setRefundAmount(new BigDecimal("200.00"));
        storedRefund.setRefundStatus(PaymentRefundStatus.APPROVED);
        when(refundRepository.findWithLockByPaymentRefundId(88L)).thenReturn(Optional.of(storedRefund));

        PaymentRefundResponse initiated = refundService.initiateAdminRefund(
                99L, 50L, new AdminRefundRequest(new BigDecimal("200.00"), PaymentRefundReason.PRODUCT_RETURN, PaymentRefundMethod.ORIGINAL_PAYMENT_METHOD, null, "Final 200")
        );
        assertEquals(PaymentRefundStatus.PROCESSING, initiated.refundStatus());
        assertEquals("rfnd_rzp_88", initiated.gatewayRefundId());

        // Refund webhook settles Payment -> PARTIALLY_REFUNDED when processed sum < captured amount
        storedRefund.setGatewayRefundId("rfnd_rzp_88");
        long nowEpoch = Instant.now().getEpochSecond();
        String refundWebhook = """
                {
                  "event":"refund.processed",
                  "created_at":%d,
                  "payload":{"refund":{"entity":{"id":"rfnd_rzp_88","payment_id":"pay_rzp_50","amount":20000,"currency":"INR"}}}
                }""".formatted(nowEpoch);
        String sig = RazorpayPaymentGateway.hmacSha256Hex(refundWebhook, TEST_WEBHOOK_SECRET);
        when(webhookEventRepository.findByPaymentProviderIgnoreCaseAndProviderEventId("RAZORPAY", "evt_ref_88"))
                .thenReturn(Optional.empty());
        when(webhookEventRepository.save(any(PaymentWebhookEvent.class))).thenAnswer(inv -> {
            PaymentWebhookEvent ev = inv.getArgument(0);
            if (ev.getWebhookEventId() == null) {
                ReflectionTestUtils.setField(ev, "webhookEventId", 701L);
            }
            return ev;
        });
        when(refundRepository.findByGatewayRefundId("rfnd_rzp_88")).thenReturn(Optional.of(storedRefund));
        when(refundRepository.findByPayment_PaymentIdOrderByPaymentRefundIdDesc(50L)).thenReturn(List.of(storedRefund));

        webhookService.processWebhook("RAZORPAY", refundWebhook, sig, "evt_ref_88", String.valueOf(nowEpoch));
        assertEquals(PaymentRefundStatus.PROCESSED, storedRefund.getRefundStatus());
        assertEquals(PaymentStatus.PARTIALLY_REFUNDED, payment.getPaymentStatus());
    }

    @Test
    @DisplayName("Reconciliation: identifies MATCHED, AMOUNT_MISMATCH, MISSING_IN_GATEWAY, and MISSING_IN_INTERNAL")
    void reconciliationDiscrepancyDetection() {
        User admin = mockUser(99L);
        when(userRepository.findById(99L)).thenReturn(Optional.of(admin));

        Payment pMatched = new Payment();
        ReflectionTestUtils.setField(pMatched, "paymentId", 1L);
        pMatched.setPaymentProvider("RAZORPAY");
        pMatched.setPaymentStatus(PaymentStatus.CAPTURED);
        pMatched.setPaymentAmount(new BigDecimal("100.00"));
        pMatched.setProviderPaymentId("pay_1");
        pMatched.setCurrencyCode("INR");

        Payment pMismatch = new Payment();
        ReflectionTestUtils.setField(pMismatch, "paymentId", 2L);
        pMismatch.setPaymentProvider("RAZORPAY");
        pMismatch.setPaymentStatus(PaymentStatus.CAPTURED);
        pMismatch.setPaymentAmount(new BigDecimal("200.00"));
        pMismatch.setProviderPaymentId("pay_2");
        pMismatch.setCurrencyCode("INR");

        Payment pMissingInGw = new Payment();
        ReflectionTestUtils.setField(pMissingInGw, "paymentId", 3L);
        pMissingInGw.setPaymentProvider("RAZORPAY");
        pMissingInGw.setPaymentStatus(PaymentStatus.CAPTURED);
        pMissingInGw.setPaymentAmount(new BigDecimal("300.00"));
        pMissingInGw.setProviderPaymentId("pay_3");
        pMissingInGw.setCurrencyCode("INR");

        when(paymentRepository.findByPaymentProviderIgnoreCaseAndInitiatedAtBetween(eq("RAZORPAY"), any(), any()))
                .thenReturn(List.of(pMatched, pMismatch, pMissingInGw));
        when(reconciliationRepository.save(any(PaymentReconciliation.class))).thenAnswer(inv -> {
            PaymentReconciliation r = inv.getArgument(0);
            if (r.getReconciliationId() == null) {
                ReflectionTestUtils.setField(r, "reconciliationId", 15L);
            }
            return r;
        });
        when(reconciliationItemRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        ReconciliationResponse resp = reconciliationService.runReconciliation(99L, new ReconciliationRequest(
                "RAZORPAY",
                ReconciliationType.DAILY,
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now(),
                "End of day settlement check",
                List.of(
                        new GatewaySettlementRecord("pay_1", "ord_1", new BigDecimal("100.00"), "INR", LocalDateTime.now()),
                        new GatewaySettlementRecord("pay_2", "ord_2", new BigDecimal("190.00"), "INR", LocalDateTime.now()),
                        new GatewaySettlementRecord("pay_ghost", "ord_x", new BigDecimal("50.00"), "INR", LocalDateTime.now())
                )
        ));

        assertEquals(ReconciliationStatus.COMPLETED_WITH_DISCREPANCIES, resp.reconciliationStatus());
        assertEquals(new BigDecimal("600.00"), resp.internalTotalAmount());
        assertEquals(new BigDecimal("340.00"), resp.gatewayTotalAmount());
        assertEquals(new BigDecimal("260.00"), resp.discrepancyAmount());
        assertTrue(resp.items().stream().anyMatch(i -> i.matchStatus() == ReconciliationMatchStatus.MATCHED));
        assertTrue(resp.items().stream().anyMatch(i -> i.matchStatus() == ReconciliationMatchStatus.AMOUNT_MISMATCH));
        assertTrue(resp.items().stream().anyMatch(i -> i.matchStatus() == ReconciliationMatchStatus.MISSING_IN_GATEWAY));
        assertTrue(resp.items().stream().anyMatch(i -> i.matchStatus() == ReconciliationMatchStatus.MISSING_IN_INTERNAL));
    }

    private User mockUser(Long id) {
        User u = new User();
        ReflectionTestUtils.setField(u, "userId", id);
        return u;
    }

    private OrderEntity mockOrder(Long id, String num, User user, OrderStatus status, OrderType type, BigDecimal total) {
        OrderEntity o = new OrderEntity();
        ReflectionTestUtils.setField(o, "orderId", id);
        o.setOrderNumber(num);
        o.setUser(user);
        o.setOrderStatus(status);
        o.setOrderType(type);
        o.setCurrencyCode("INR");
        o.setGrandTotal(total);
        return o;
    }
}
