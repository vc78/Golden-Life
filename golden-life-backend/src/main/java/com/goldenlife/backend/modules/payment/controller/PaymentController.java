package com.goldenlife.backend.modules.payment.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.payment.dto.request.CustomerRefundRequest;
import com.goldenlife.backend.modules.payment.dto.request.InitiatePaymentRequest;
import com.goldenlife.backend.modules.payment.dto.request.VerifyCheckoutCallbackRequest;
import com.goldenlife.backend.modules.payment.dto.response.PaymentMethodResponse;
import com.goldenlife.backend.modules.payment.dto.response.PaymentPagedResponse;
import com.goldenlife.backend.modules.payment.dto.response.PaymentRefundResponse;
import com.goldenlife.backend.modules.payment.dto.response.PaymentResponse;
import com.goldenlife.backend.modules.payment.dto.response.WebhookEventResponse;
import com.goldenlife.backend.modules.payment.service.PaymentMethodService;
import com.goldenlife.backend.modules.payment.service.PaymentRefundService;
import com.goldenlife.backend.modules.payment.service.PaymentService;
import com.goldenlife.backend.modules.payment.service.PaymentWebhookService;
import com.goldenlife.backend.modules.security.service.SecurityContextUserResolver;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentMethodService methodService;
    private final PaymentRefundService refundService;
    private final PaymentWebhookService webhookService;
    private final SecurityContextUserResolver userResolver;

    public PaymentController(
            PaymentService paymentService,
            PaymentMethodService methodService,
            PaymentRefundService refundService,
            PaymentWebhookService webhookService,
            SecurityContextUserResolver userResolver
    ) {
        this.paymentService = paymentService;
        this.methodService = methodService;
        this.refundService = refundService;
        this.webhookService = webhookService;
        this.userResolver = userResolver;
    }

    @PostMapping("/initiate")
    public ResponseEntity<ApiResponse<PaymentResponse>> initiatePayment(
            @Valid @RequestBody InitiatePaymentRequest request,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        PaymentResponse initiated = paymentService.initiatePayment(currentUser.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment initiated successfully", initiated));
    }

    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<PaymentResponse>> verifyCheckoutCallback(
            @Valid @RequestBody VerifyCheckoutCallbackRequest request,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Payment signature verified; awaiting final webhook capture",
                paymentService.verifyCheckoutCallback(currentUser.getUserId(), request)
        ));
    }

    @GetMapping("/{paymentId:\\d+}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getMyPayment(
            @PathVariable Long paymentId,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Payment retrieved successfully",
                paymentService.getCustomerPayment(currentUser.getUserId(), paymentId)
        ));
    }

    @GetMapping("/reference/{paymentReference}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getMyPaymentByReference(
            @PathVariable String paymentReference,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Payment retrieved successfully",
                paymentService.getCustomerPaymentByReference(currentUser.getUserId(), paymentReference)
        ));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<PaymentPagedResponse<PaymentResponse>>> getMyPaymentHistory(
            @PageableDefault(size = 20) Pageable pageable,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Payment history retrieved successfully",
                paymentService.getCustomerPaymentHistory(currentUser.getUserId(), pageable)
        ));
    }

    @PostMapping("/{paymentId:\\d+}/cancel")
    public ResponseEntity<ApiResponse<PaymentResponse>> cancelPendingPayment(
            @PathVariable Long paymentId,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Pending payment cancelled successfully",
                paymentService.cancelPendingPayment(currentUser.getUserId(), paymentId)
        ));
    }

    @PostMapping("/refunds/request")
    public ResponseEntity<ApiResponse<PaymentRefundResponse>> requestRefund(
            @Valid @RequestBody CustomerRefundRequest request,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        PaymentRefundResponse refund = refundService.requestCustomerRefund(currentUser.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Refund request submitted for review", refund));
    }

    @GetMapping("/refunds/{refundId:\\d+}")
    public ResponseEntity<ApiResponse<PaymentRefundResponse>> getMyRefund(
            @PathVariable Long refundId,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Refund retrieved successfully",
                refundService.getCustomerRefund(currentUser.getUserId(), refundId)
        ));
    }

    @GetMapping("/methods")
    public ResponseEntity<ApiResponse<List<PaymentMethodResponse>>> getActiveMethods() {
        return ResponseEntity.ok(ApiResponse.success(
                "Supported payment methods retrieved successfully",
                methodService.getActivePaymentMethods()
        ));
    }

    @PostMapping("/webhooks/{provider}")
    public ResponseEntity<ApiResponse<WebhookEventResponse>> handleProviderWebhook(
            @PathVariable String provider,
            @RequestBody String rawPayload,
            @RequestHeader(value = "X-Razorpay-Signature", required = false) String razorpaySignature,
            @RequestHeader(value = "X-Razorpay-Event-Id", required = false) String eventIdHeader,
            @RequestHeader(value = "X-Razorpay-Timestamp", required = false) String timestampHeader
    ) {
        WebhookEventResponse response = webhookService.processWebhook(
                provider, rawPayload, razorpaySignature, eventIdHeader, timestampHeader
        );
        return ResponseEntity.ok(ApiResponse.success("Webhook processed", response));
    }
}
