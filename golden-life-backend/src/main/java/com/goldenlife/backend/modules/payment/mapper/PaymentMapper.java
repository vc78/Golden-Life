package com.goldenlife.backend.modules.payment.mapper;

import com.goldenlife.backend.modules.payment.dto.response.PaymentMethodResponse;
import com.goldenlife.backend.modules.payment.dto.response.PaymentRefundResponse;
import com.goldenlife.backend.modules.payment.dto.response.PaymentResponse;
import com.goldenlife.backend.modules.payment.dto.response.PaymentTransactionResponse;
import com.goldenlife.backend.modules.payment.dto.response.ReconciliationItemResponse;
import com.goldenlife.backend.modules.payment.dto.response.ReconciliationResponse;
import com.goldenlife.backend.modules.payment.dto.response.WebhookEventResponse;
import com.goldenlife.backend.modules.payment.entity.Payment;
import com.goldenlife.backend.modules.payment.entity.PaymentMethod;
import com.goldenlife.backend.modules.payment.entity.PaymentReconciliation;
import com.goldenlife.backend.modules.payment.entity.PaymentReconciliationItem;
import com.goldenlife.backend.modules.payment.entity.PaymentRefund;
import com.goldenlife.backend.modules.payment.entity.PaymentTransaction;
import com.goldenlife.backend.modules.payment.entity.PaymentWebhookEvent;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PaymentMapper {

    public PaymentMethodResponse toMethodResponse(PaymentMethod method) {
        return new PaymentMethodResponse(
                method.getPaymentMethodId(),
                method.getMethodCode(),
                method.getMethodName(),
                method.getMethodType(),
                method.getPaymentProvider(),
                method.isOnline(),
                method.isSupportsRefunds(),
                method.isActive(),
                method.getDisplayOrder()
        );
    }

    public PaymentTransactionResponse toTransactionResponse(PaymentTransaction tx) {
        return new PaymentTransactionResponse(
                tx.getTransactionId(),
                tx.getTransactionReference(),
                tx.getProviderTransactionId(),
                tx.getTransactionType(),
                tx.getTransactionStatus(),
                tx.getTransactionAmount(),
                tx.getCurrencyCode(),
                tx.getProviderResponseCode(),
                tx.getProviderResponseMessage(),
                tx.getTransactionStartedAt(),
                tx.getTransactionCompletedAt()
        );
    }

    public PaymentResponse toPaymentResponse(Payment payment, List<PaymentTransaction> transactions, String checkoutKeyId) {
        return new PaymentResponse(
                payment.getPaymentId(),
                payment.getPaymentNumber(),
                payment.getOrder().getOrderId(),
                payment.getOrder().getOrderNumber(),
                payment.getUser().getUserId(),
                payment.getPaymentMethod() != null ? payment.getPaymentMethod().getPaymentMethodId() : null,
                payment.getPaymentProvider(),
                payment.getPaymentStatus(),
                payment.getCurrencyCode(),
                payment.getPaymentAmount(),
                payment.getProviderOrderId(),
                payment.getProviderPaymentId(),
                checkoutKeyId,
                payment.getInitiatedAt(),
                payment.getAuthorizedAt(),
                payment.getCapturedAt(),
                payment.getFailedAt(),
                payment.getFailureCode(),
                payment.getFailureReason(),
                transactions.stream().map(this::toTransactionResponse).toList()
        );
    }

    public PaymentRefundResponse toRefundResponse(PaymentRefund refund) {
        return new PaymentRefundResponse(
                refund.getPaymentRefundId(),
                refund.getRefundNumber(),
                refund.getPayment().getPaymentId(),
                refund.getOrder().getOrderId(),
                refund.getOrderRefund() != null ? refund.getOrderRefund().getRefundId() : null,
                refund.getRefundReason(),
                refund.getRefundStatus(),
                refund.getRefundAmount(),
                refund.getCurrencyCode(),
                refund.getRefundMethod(),
                refund.getGatewayRefundId(),
                refund.getCustomerReason(),
                refund.getAdminNotes(),
                refund.getRequestedAt(),
                refund.getReviewedAt(),
                refund.getProcessedAt()
        );
    }

    public WebhookEventResponse toWebhookResponse(PaymentWebhookEvent event, boolean duplicate) {
        return new WebhookEventResponse(
                event.getWebhookEventId(),
                event.getPaymentProvider(),
                event.getProviderEventId(),
                event.getEventType(),
                event.isSignatureVerified(),
                event.getProcessingStatus(),
                duplicate,
                event.getReceivedAt(),
                event.getProcessedAt()
        );
    }

    public ReconciliationItemResponse toReconciliationItemResponse(PaymentReconciliationItem item) {
        return new ReconciliationItemResponse(
                item.getReconciliationItemId(),
                item.getPayment() != null ? item.getPayment().getPaymentId() : null,
                item.getTransaction() != null ? item.getTransaction().getTransactionId() : null,
                item.getGatewayTransactionReference(),
                item.getGatewayOrderReference(),
                item.getItemType(),
                item.getMatchStatus(),
                item.getInternalAmount(),
                item.getGatewayAmount(),
                item.getDiscrepancyAmount(),
                item.getCurrencyCode(),
                item.getInvestigationNotes(),
                item.getCreatedAt()
        );
    }

    public ReconciliationResponse toReconciliationResponse(
            PaymentReconciliation reconciliation,
            List<PaymentReconciliationItem> items
    ) {
        return new ReconciliationResponse(
                reconciliation.getReconciliationId(),
                reconciliation.getReconciliationNumber(),
                reconciliation.getPaymentProvider(),
                reconciliation.getReconciliationType(),
                reconciliation.getReconciliationStatus(),
                reconciliation.getPeriodStart(),
                reconciliation.getPeriodEnd(),
                reconciliation.getTotalGatewayTransactions(),
                reconciliation.getTotalInternalTransactions(),
                reconciliation.getGatewayTotalAmount(),
                reconciliation.getInternalTotalAmount(),
                reconciliation.getDiscrepancyAmount(),
                reconciliation.getStartedAt(),
                reconciliation.getCompletedAt(),
                reconciliation.getReconciliationNotes(),
                items.stream().map(this::toReconciliationItemResponse).toList()
        );
    }
}
