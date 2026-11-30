package com.goldenlife.backend.modules.payment.integration;

import com.goldenlife.backend.integration.contract.finance.FinancePostingContract;
import com.goldenlife.backend.integration.contract.notification.NotificationPublishContract;
import com.goldenlife.backend.modules.order.entity.OrderEntity;
import com.goldenlife.backend.modules.order.entity.OrderStatusHistory;
import com.goldenlife.backend.modules.order.enums.OrderStatus;
import com.goldenlife.backend.modules.order.enums.OrderType;
import com.goldenlife.backend.modules.order.repository.OrderEntityRepository;
import com.goldenlife.backend.modules.order.repository.OrderStatusHistoryRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Transitions linked Order and notifies Membership only upon verified payment capture/refund.
 */
@Service
public class OrderStatusCallbackService {

    private final OrderEntityRepository orderRepository;
    private final OrderStatusHistoryRepository historyRepository;
    private final ObjectProvider<PaymentMembershipNotificationPort> membershipPortProvider;
    private final ObjectProvider<FinancePostingContract> financePostingProvider;
    private final ObjectProvider<NotificationPublishContract> notificationPublishProvider;

    public OrderStatusCallbackService(
            OrderEntityRepository orderRepository,
            OrderStatusHistoryRepository historyRepository,
            ObjectProvider<PaymentMembershipNotificationPort> membershipPortProvider
    ) {
        this(orderRepository, historyRepository, membershipPortProvider, null, null);
    }

    @Autowired
    public OrderStatusCallbackService(
            OrderEntityRepository orderRepository,
            OrderStatusHistoryRepository historyRepository,
            ObjectProvider<PaymentMembershipNotificationPort> membershipPortProvider,
            ObjectProvider<FinancePostingContract> financePostingProvider,
            ObjectProvider<NotificationPublishContract> notificationPublishProvider
    ) {
        this.orderRepository = orderRepository;
        this.historyRepository = historyRepository;
        this.membershipPortProvider = membershipPortProvider;
        this.financePostingProvider = financePostingProvider;
        this.notificationPublishProvider = notificationPublishProvider;
    }

    public void notifyVerifiedCapture(OrderEntity lockedOrder, Long paymentId, String paymentNumber, BigDecimal amount) {
        if (lockedOrder.getOrderStatus() == OrderStatus.PENDING_CONFIRMATION) {
            lockedOrder.setOrderStatus(OrderStatus.CONFIRMED);
            if (lockedOrder.getConfirmedAt() == null) {
                lockedOrder.setConfirmedAt(LocalDateTime.now());
            }
            orderRepository.save(lockedOrder);

            OrderStatusHistory history = new OrderStatusHistory();
            history.setOrder(lockedOrder);
            history.setPreviousStatus(OrderStatus.PENDING_CONFIRMATION);
            history.setNewStatus(OrderStatus.CONFIRMED);
            history.setChangedBy(lockedOrder.getUser());
            history.setChangeReason("Verified payment captured: " + paymentNumber);
            historyRepository.save(history);
        }

        if (lockedOrder.getOrderType() == OrderType.MEMBERSHIP || lockedOrder.getOrderType() == OrderType.MIXED) {
            PaymentMembershipNotificationPort membershipPort = membershipPortProvider.getIfAvailable();
            if (membershipPort != null) {
                membershipPort.onMembershipPaymentCaptured(
                        lockedOrder.getOrderId(),
                        lockedOrder.getUser().getUserId(),
                        paymentId,
                        amount
                );
            }
        }

        if (financePostingProvider != null) {
            FinancePostingContract finance = financePostingProvider.getIfAvailable();
            if (finance != null) {
                finance.post(new FinancePostingContract.PostingRequest(
                        "payment-capture:" + paymentId,
                        "payment",
                        paymentNumber,
                        "Verified payment captured for order " + lockedOrder.getOrderNumber(),
                        amount,
                        amount,
                        lockedOrder.getCurrencyCode()
                ));
            }
        }
        if (notificationPublishProvider != null) {
            NotificationPublishContract notifier = notificationPublishProvider.getIfAvailable();
            if (notifier != null) {
                notifier.publish(new NotificationPublishContract.NotificationRequest(
                        "payment-capture-notif:" + paymentId,
                        lockedOrder.getUser().getUserId(),
                        "IN_APP",
                        "PAYMENT_CONFIRMED",
                        "ORDER",
                        lockedOrder.getOrderId().toString()
                ));
            }
        }
    }

    public void notifyVerifiedRefund(OrderEntity order, Long paymentId, BigDecimal refundAmount) {
        if (order.getOrderType() == OrderType.MEMBERSHIP || order.getOrderType() == OrderType.MIXED) {
            PaymentMembershipNotificationPort membershipPort = membershipPortProvider.getIfAvailable();
            if (membershipPort != null) {
                membershipPort.onMembershipPaymentRefunded(
                        order.getOrderId(),
                        order.getUser().getUserId(),
                        paymentId,
                        refundAmount
                );
            }
        }
        if (financePostingProvider != null) {
            FinancePostingContract finance = financePostingProvider.getIfAvailable();
            if (finance != null) {
                finance.post(new FinancePostingContract.PostingRequest(
                        "payment-refund:" + paymentId,
                        "refund",
                        "REFUND-" + paymentId,
                        "Verified refund for order " + order.getOrderNumber(),
                        refundAmount,
                        refundAmount,
                        order.getCurrencyCode()
                ));
            }
        }
        if (notificationPublishProvider != null) {
            NotificationPublishContract notifier = notificationPublishProvider.getIfAvailable();
            if (notifier != null) {
                notifier.publish(new NotificationPublishContract.NotificationRequest(
                        "payment-refund-notif:" + paymentId,
                        order.getUser().getUserId(),
                        "IN_APP",
                        "PAYMENT_REFUNDED",
                        "ORDER",
                        order.getOrderId().toString()
                ));
            }
        }
    }
}
