package com.goldenlife.backend.modules.order.service.impl;

import com.goldenlife.backend.modules.order.dto.request.CancelOrderRequest;
import com.goldenlife.backend.modules.order.dto.response.OrderCancellationResponse;
import com.goldenlife.backend.modules.order.entity.OrderCancellation;
import com.goldenlife.backend.modules.order.entity.OrderEntity;
import com.goldenlife.backend.modules.order.entity.OrderItem;
import com.goldenlife.backend.modules.order.entity.OrderRefund;
import com.goldenlife.backend.modules.order.entity.OrderStatusHistory;
import com.goldenlife.backend.modules.order.enums.CancellationCategory;
import com.goldenlife.backend.modules.order.enums.CancellationStatus;
import com.goldenlife.backend.modules.order.enums.OrderStatus;
import com.goldenlife.backend.modules.order.enums.RefundMethod;
import com.goldenlife.backend.modules.order.enums.RefundReason;
import com.goldenlife.backend.modules.order.enums.RefundStatus;
import com.goldenlife.backend.modules.order.exception.OrderCancellationNotAllowedException;
import com.goldenlife.backend.modules.order.exception.OrderNotFoundException;
import com.goldenlife.backend.modules.order.exception.OrderOwnershipException;
import com.goldenlife.backend.modules.order.integration.OrderInventoryReservationPort;
import com.goldenlife.backend.modules.order.integration.OrderPaymentIntegrationPort;
import com.goldenlife.backend.modules.order.lifecycle.OrderLifecycleValidator;
import com.goldenlife.backend.modules.order.mapper.OrderMapper;
import com.goldenlife.backend.modules.order.repository.OrderCancellationRepository;
import com.goldenlife.backend.modules.order.repository.OrderEntityRepository;
import com.goldenlife.backend.modules.order.repository.OrderItemRepository;
import com.goldenlife.backend.modules.order.repository.OrderRefundRepository;
import com.goldenlife.backend.modules.order.repository.OrderStatusHistoryRepository;
import com.goldenlife.backend.modules.order.service.OrderCancellationService;
import com.goldenlife.backend.modules.order.validation.OrderReferenceGenerator;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderCancellationServiceImpl implements OrderCancellationService {

    private final OrderEntityRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderCancellationRepository cancellationRepository;
    private final OrderStatusHistoryRepository statusHistoryRepository;
    private final OrderRefundRepository refundRepository;
    private final UserRepository userRepository;
    private final OrderLifecycleValidator lifecycleValidator;
    private final OrderMapper orderMapper;
    private final ObjectProvider<OrderInventoryReservationPort> inventoryPortProvider;
    private final ObjectProvider<OrderPaymentIntegrationPort> paymentPortProvider;

    public OrderCancellationServiceImpl(
            OrderEntityRepository orderRepository,
            OrderItemRepository orderItemRepository,
            OrderCancellationRepository cancellationRepository,
            OrderStatusHistoryRepository statusHistoryRepository,
            OrderRefundRepository refundRepository,
            UserRepository userRepository,
            OrderLifecycleValidator lifecycleValidator,
            OrderMapper orderMapper,
            ObjectProvider<OrderInventoryReservationPort> inventoryPortProvider,
            ObjectProvider<OrderPaymentIntegrationPort> paymentPortProvider
    ) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cancellationRepository = cancellationRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.refundRepository = refundRepository;
        this.userRepository = userRepository;
        this.lifecycleValidator = lifecycleValidator;
        this.orderMapper = orderMapper;
        this.inventoryPortProvider = inventoryPortProvider;
        this.paymentPortProvider = paymentPortProvider;
    }

    @Override
    @Transactional
    public OrderCancellationResponse cancelCustomerOrder(Long authenticatedUserId, Long orderId, CancelOrderRequest request) {
        OrderEntity order = orderRepository.findWithLockByOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));
        if (!order.getUser().getUserId().equals(authenticatedUserId)) {
            throw new OrderOwnershipException("You do not have permission to cancel this order");
        }
        lifecycleValidator.validateCustomerCancellationEligibility(order);
        return executeCancellation(order, authenticatedUserId, null, request);
    }

    @Override
    @Transactional
    public OrderCancellationResponse cancelOrderAsAdmin(Long adminUserId, Long orderId, CancelOrderRequest request) {
        OrderEntity order = orderRepository.findWithLockByOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));
        lifecycleValidator.validateAdminCancellationEligibility(order);
        return executeCancellation(order, adminUserId, adminUserId, request);
    }

    private OrderCancellationResponse executeCancellation(
            OrderEntity order,
            Long requestedByUserId,
            Long approvedByUserId,
            CancelOrderRequest request
    ) {
        boolean duplicate = cancellationRepository.existsByOrder_OrderIdAndCancellationStatusIn(
                order.getOrderId(),
                List.of(CancellationStatus.REQUESTED, CancellationStatus.UNDER_REVIEW, CancellationStatus.APPROVED, CancellationStatus.PROCESSED)
        );
        if (duplicate) {
            throw new OrderCancellationNotAllowedException("Cancellation has already been recorded for this order");
        }

        User requester = userRepository.findById(requestedByUserId)
                .orElseThrow(() -> new UserNotFoundException("Requesting user not found"));
        User approver = approvedByUserId != null
                ? userRepository.findById(approvedByUserId).orElseThrow(() -> new UserNotFoundException("Approver user not found"))
                : null;

        OrderPaymentIntegrationPort paymentPort = paymentPortProvider.getIfAvailable();
        boolean paid = paymentPort != null
                && order.getGrandTotal().compareTo(BigDecimal.ZERO) > 0
                && paymentPort.isOrderPaymentCaptured(order.getOrderId());

        LocalDateTime now = LocalDateTime.now();
        OrderStatus previousStatus = order.getOrderStatus();
        order.setOrderStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(now);
        OrderEntity savedOrder = orderRepository.save(order);

        List<OrderItem> items = orderItemRepository.findByOrderIdWithVariant(order.getOrderId());
        for (OrderItem item : items) {
            BigDecimal remaining = item.getQuantity().subtract(item.getFulfilledQuantity()).max(BigDecimal.ZERO);
            item.setCancelledQuantity(remaining);
        }
        orderItemRepository.saveAll(items);

        OrderCancellation cancellation = new OrderCancellation();
        cancellation.setCancellationReference(OrderReferenceGenerator.generateReference("GL-CAN"));
        cancellation.setOrder(savedOrder);
        cancellation.setRequestedBy(requester);
        cancellation.setApprovedBy(approver);
        cancellation.setCancellationCategory(
                request.category() != null ? request.category() : CancellationCategory.CUSTOMER_REQUEST
        );
        cancellation.setCancellationReason(request.reason().trim());
        cancellation.setCancellationStatus(CancellationStatus.PROCESSED);
        cancellation.setRefundRequired(paid);
        cancellation.setRequestedAt(now);
        cancellation.setReviewedAt(approver != null ? now : null);
        cancellation.setProcessedAt(now);
        cancellation.setAdminNotes(request.adminNotes() != null ? request.adminNotes().trim() : null);
        OrderCancellation savedCancellation = cancellationRepository.save(cancellation);

        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrder(savedOrder);
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(OrderStatus.CANCELLED);
        history.setChangedBy(requester);
        history.setChangeReason(request.reason().trim());
        statusHistoryRepository.save(history);

        OrderInventoryReservationPort inventoryPort = inventoryPortProvider.getIfAvailable();
        if (inventoryPort != null) {
            inventoryPort.releaseReservationsForOrder(savedOrder.getOrderId(), request.reason().trim());
        }

        if (paid) {
            OrderRefund refund = new OrderRefund();
            refund.setRefundReference(OrderReferenceGenerator.generateReference("GL-RFD"));
            refund.setOrder(savedOrder);
            refund.setOrderCancellation(savedCancellation);
            refund.setRefundAmount(savedOrder.getGrandTotal());
            refund.setRefundReason(RefundReason.ORDER_CANCELLATION);
            refund.setRefundStatus(RefundStatus.PENDING);
            refund.setRefundMethod(RefundMethod.ORIGINAL_PAYMENT_METHOD);
            refund.setInitiatedBy(requester);
            refund.setInitiatedAt(now);
            OrderRefund savedRefund = refundRepository.save(refund);

            OrderPaymentIntegrationPort.RefundInitiationResult refundResult = paymentPort.initiateRefund(
                    savedOrder.getOrderId(),
                    savedRefund.getRefundId(),
                    savedRefund.getRefundReference(),
                    savedRefund.getRefundAmount(),
                    request.reason().trim()
            );
            if (refundResult != null && refundResult.accepted()) {
                savedRefund.setRefundStatus(RefundStatus.PROCESSING);
                savedRefund.setGatewayRefundId(refundResult.gatewayRefundId());
            } else {
                savedRefund.setRefundStatus(RefundStatus.FAILED);
                savedRefund.setFailureReason(refundResult != null ? refundResult.message() : "Refund gateway did not accept request");
            }
            refundRepository.save(savedRefund);
        }

        return orderMapper.toCancellationResponse(savedCancellation);
    }
}
