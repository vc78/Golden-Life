package com.goldenlife.backend.modules.payment.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.payment.constants.PaymentConstants;
import com.goldenlife.backend.modules.payment.dto.request.AdminRefundRequest;
import com.goldenlife.backend.modules.payment.dto.request.ReconciliationRequest;
import com.goldenlife.backend.modules.payment.dto.request.TogglePaymentMethodRequest;
import com.goldenlife.backend.modules.payment.dto.response.PaymentMethodResponse;
import com.goldenlife.backend.modules.payment.dto.response.PaymentPagedResponse;
import com.goldenlife.backend.modules.payment.dto.response.PaymentRefundResponse;
import com.goldenlife.backend.modules.payment.dto.response.PaymentResponse;
import com.goldenlife.backend.modules.payment.dto.response.ReconciliationResponse;
import com.goldenlife.backend.modules.payment.enums.PaymentStatus;
import com.goldenlife.backend.modules.payment.service.PaymentMethodService;
import com.goldenlife.backend.modules.payment.service.PaymentReconciliationService;
import com.goldenlife.backend.modules.payment.service.PaymentRefundService;
import com.goldenlife.backend.modules.payment.service.PaymentService;
import com.goldenlife.backend.modules.security.service.AuthorizationEvaluationService;
import com.goldenlife.backend.modules.security.service.SecurityContextUserResolver;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/payments")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_ADMIN') or hasAnyAuthority('FINANCE_VIEW','FINANCE_MANAGE','REFUND_PROCESS')")
public class AdminPaymentController {

    private final PaymentService paymentService;
    private final PaymentMethodService methodService;
    private final PaymentRefundService refundService;
    private final PaymentReconciliationService reconciliationService;
    private final AuthorizationEvaluationService evaluationService;
    private final SecurityContextUserResolver userResolver;

    public AdminPaymentController(
            PaymentService paymentService,
            PaymentMethodService methodService,
            PaymentRefundService refundService,
            PaymentReconciliationService reconciliationService,
            AuthorizationEvaluationService evaluationService,
            SecurityContextUserResolver userResolver
    ) {
        this.paymentService = paymentService;
        this.methodService = methodService;
        this.refundService = refundService;
        this.reconciliationService = reconciliationService;
        this.evaluationService = evaluationService;
        this.userResolver = userResolver;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PaymentPagedResponse<PaymentResponse>>> listPayments(
            @RequestParam(required = false) PaymentStatus status,
            @PageableDefault(size = 20) Pageable pageable,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, PaymentConstants.PERMISSION_FINANCE_VIEW);
        return ResponseEntity.ok(ApiResponse.success(
                "Payments retrieved successfully",
                paymentService.getAdminPaymentsByStatus(status, pageable)
        ));
    }

    @GetMapping("/{paymentId:\\d+}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPayment(
            @PathVariable Long paymentId,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, PaymentConstants.PERMISSION_FINANCE_VIEW);
        return ResponseEntity.ok(ApiResponse.success(
                "Payment retrieved successfully",
                paymentService.getAdminPayment(paymentId)
        ));
    }

    @GetMapping("/{paymentId:\\d+}/refunds")
    public ResponseEntity<ApiResponse<List<PaymentRefundResponse>>> listPaymentRefunds(
            @PathVariable Long paymentId,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, PaymentConstants.PERMISSION_FINANCE_VIEW);
        return ResponseEntity.ok(ApiResponse.success(
                "Payment refunds retrieved successfully",
                refundService.getRefundsForPayment(paymentId)
        ));
    }

    @PostMapping("/{paymentId:\\d+}/refunds")
    public ResponseEntity<ApiResponse<PaymentRefundResponse>> initiateAdminRefund(
            @PathVariable Long paymentId,
            @Valid @RequestBody AdminRefundRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, PaymentConstants.PERMISSION_REFUND_PROCESS);
        User admin = userResolver.requireActiveAuthenticatedUser(authentication);
        PaymentRefundResponse response = refundService.initiateAdminRefund(admin.getUserId(), paymentId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Refund initiated", response));
    }

    @GetMapping("/methods")
    public ResponseEntity<ApiResponse<List<PaymentMethodResponse>>> getAllMethods(Authentication authentication) {
        evaluationService.requirePermission(authentication, PaymentConstants.PERMISSION_FINANCE_VIEW);
        return ResponseEntity.ok(ApiResponse.success(
                "All payment methods retrieved successfully",
                methodService.getAllPaymentMethodsForAdmin()
        ));
    }

    @PatchMapping("/methods/{methodId:\\d+}")
    public ResponseEntity<ApiResponse<PaymentMethodResponse>> toggleMethod(
            @PathVariable Long methodId,
            @RequestBody TogglePaymentMethodRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, PaymentConstants.PERMISSION_FINANCE_MANAGE);
        return ResponseEntity.ok(ApiResponse.success(
                "Payment method updated successfully",
                methodService.setPaymentMethodActive(methodId, request.active())
        ));
    }

    @GetMapping("/reconciliation")
    public ResponseEntity<ApiResponse<PaymentPagedResponse<ReconciliationResponse>>> listReconciliations(
            @PageableDefault(size = 20) Pageable pageable,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, PaymentConstants.PERMISSION_FINANCE_VIEW);
        return ResponseEntity.ok(ApiResponse.success(
                "Reconciliations retrieved successfully",
                reconciliationService.listReconciliations(pageable)
        ));
    }

    @PostMapping("/reconciliation")
    public ResponseEntity<ApiResponse<ReconciliationResponse>> runReconciliation(
            @Valid @RequestBody ReconciliationRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, PaymentConstants.PERMISSION_FINANCE_MANAGE);
        User admin = userResolver.requireActiveAuthenticatedUser(authentication);
        ReconciliationResponse response = reconciliationService.runReconciliation(admin.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Reconciliation completed", response));
    }

    @GetMapping("/reconciliation/{reconciliationId:\\d+}")
    public ResponseEntity<ApiResponse<ReconciliationResponse>> getReconciliation(
            @PathVariable Long reconciliationId,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, PaymentConstants.PERMISSION_FINANCE_VIEW);
        return ResponseEntity.ok(ApiResponse.success(
                "Reconciliation retrieved successfully",
                reconciliationService.getReconciliation(reconciliationId)
        ));
    }
}
