package com.goldenlife.backend.modules.order.service.impl;

import com.goldenlife.backend.modules.order.dto.request.AdminReturnDecisionRequest;
import com.goldenlife.backend.modules.order.dto.request.ReturnItemQuantityRequest;
import com.goldenlife.backend.modules.order.dto.request.ReturnRequest;
import com.goldenlife.backend.modules.order.dto.response.RefundResponse;
import com.goldenlife.backend.modules.order.dto.response.ReturnResponse;
import com.goldenlife.backend.modules.order.entity.OrderEntity;
import com.goldenlife.backend.modules.order.entity.OrderItem;
import com.goldenlife.backend.modules.order.entity.OrderRefund;
import com.goldenlife.backend.modules.order.entity.OrderReturn;
import com.goldenlife.backend.modules.order.entity.OrderReturnItem;
import com.goldenlife.backend.modules.order.entity.OrderStatusHistory;
import com.goldenlife.backend.modules.order.enums.OrderStatus;
import com.goldenlife.backend.modules.order.enums.RefundMethod;
import com.goldenlife.backend.modules.order.enums.RefundReason;
import com.goldenlife.backend.modules.order.enums.RefundStatus;
import com.goldenlife.backend.modules.order.enums.ReturnMethod;
import com.goldenlife.backend.modules.order.enums.ReturnStatus;
import com.goldenlife.backend.modules.order.exception.OrderNotFoundException;
import com.goldenlife.backend.modules.order.exception.OrderOwnershipException;
import com.goldenlife.backend.modules.order.exception.ReturnNotAllowedException;
import com.goldenlife.backend.modules.order.exception.ReturnQuantityExceededException;
import com.goldenlife.backend.modules.order.integration.OrderPaymentIntegrationPort;
import com.goldenlife.backend.modules.order.lifecycle.OrderLifecycleValidator;
import com.goldenlife.backend.modules.order.mapper.OrderMapper;
import com.goldenlife.backend.modules.order.pricing.OrderPricingService;
import com.goldenlife.backend.modules.order.repository.OrderEntityRepository;
import com.goldenlife.backend.modules.order.repository.OrderItemRepository;
import com.goldenlife.backend.modules.order.repository.OrderRefundRepository;
import com.goldenlife.backend.modules.order.repository.OrderReturnItemRepository;
import com.goldenlife.backend.modules.order.repository.OrderReturnRepository;
import com.goldenlife.backend.modules.order.repository.OrderStatusHistoryRepository;
import com.goldenlife.backend.modules.order.service.OrderReturnService;
import com.goldenlife.backend.modules.order.validation.OrderReferenceGenerator;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OrderReturnServiceImpl implements OrderReturnService {

    private final OrderEntityRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderReturnRepository returnRepository;
    private final OrderReturnItemRepository returnItemRepository;
    private final OrderRefundRepository refundRepository;
    private final OrderStatusHistoryRepository statusHistoryRepository;
    private final UserRepository userRepository;
    private final OrderLifecycleValidator lifecycleValidator;
    private final OrderPricingService pricingService;
    private final OrderMapper orderMapper;
    private final ObjectProvider<OrderPaymentIntegrationPort> paymentPortProvider;

    public OrderReturnServiceImpl(
            OrderEntityRepository orderRepository,
            OrderItemRepository orderItemRepository,
            OrderReturnRepository returnRepository,
            OrderReturnItemRepository returnItemRepository,
            OrderRefundRepository refundRepository,
            OrderStatusHistoryRepository statusHistoryRepository,
            UserRepository userRepository,
            OrderLifecycleValidator lifecycleValidator,
            OrderPricingService pricingService,
            OrderMapper orderMapper,
            ObjectProvider<OrderPaymentIntegrationPort> paymentPortProvider
    ) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.returnRepository = returnRepository;
        this.returnItemRepository = returnItemRepository;
        this.refundRepository = refundRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.userRepository = userRepository;
        this.lifecycleValidator = lifecycleValidator;
        this.pricingService = pricingService;
        this.orderMapper = orderMapper;
        this.paymentPortProvider = paymentPortProvider;
    }

    @Override
    @Transactional
    public ReturnResponse createReturnRequest(Long authenticatedUserId, Long orderId, ReturnRequest request) {
        OrderEntity order = orderRepository.findWithLockByOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));
        if (!order.getUser().getUserId().equals(authenticatedUserId)) {
            throw new OrderOwnershipException("You do not have permission to request a return for this order");
        }
        LocalDateTime now = LocalDateTime.now();
        lifecycleValidator.validateReturnEligibility(order, now);

        User customer = userRepository.findById(authenticatedUserId)
                .orElseThrow(() -> new UserNotFoundException("Customer user not found"));

        OrderReturn orderReturn = new OrderReturn();
        orderReturn.setReturnReference(OrderReferenceGenerator.generateReference("GL-RET"));
        orderReturn.setOrder(order);
        orderReturn.setRequestedBy(customer);
        orderReturn.setReturnReason(request.returnReason().trim());
        orderReturn.setReturnCategory(request.returnCategory());
        orderReturn.setReturnStatus(ReturnStatus.REQUESTED);
        orderReturn.setReturnMethod(request.returnMethod() != null ? request.returnMethod() : ReturnMethod.PICKUP);
        orderReturn.setCustomerNotes(request.customerNotes() != null ? request.customerNotes().trim() : null);
        orderReturn.setRequestedAt(now);

        List<OrderReturnItem> returnItems = new ArrayList<>(request.items().size());
        Set<Long> seenOrderItemIds = new HashSet<>();

        for (ReturnItemQuantityRequest line : request.items()) {
            if (!seenOrderItemIds.add(line.orderItemId())) {
                throw new ReturnNotAllowedException("Duplicate order item in return request: " + line.orderItemId());
            }
            OrderItem orderItem = orderItemRepository.findByOrderItemIdAndOrder_OrderId(line.orderItemId(), orderId)
                    .orElseThrow(() -> new ReturnNotAllowedException("Order item not found in order: " + line.orderItemId()));

            BigDecimal maxReturnable = orderItem.getQuantity().subtract(orderItem.getCancelledQuantity());
            BigDecimal alreadyCommitted = returnItemRepository.sumCommittedReturnQuantityByOrderItemId(orderItem.getOrderItemId());
            BigDecimal availableToReturn = maxReturnable.subtract(alreadyCommitted).max(BigDecimal.ZERO);

            if (line.quantity().compareTo(availableToReturn) > 0) {
                throw new ReturnQuantityExceededException(
                        "Requested return quantity exceeds remaining returnable quantity for item " + line.orderItemId()
                );
            }

            OrderReturnItem returnItem = new OrderReturnItem();
            returnItem.setOrderReturn(orderReturn);
            returnItem.setOrderItem(orderItem);
            returnItem.setVariant(orderItem.getVariant());
            returnItem.setRequestedQuantity(line.quantity().setScale(3, RoundingMode.HALF_UP));
            returnItem.setUnitRefundAmount(pricingService.calculateUnitRefundAmount(orderItem));
            returnItems.add(returnItem);
        }

        OrderReturn savedReturn = returnRepository.save(orderReturn);
        List<OrderReturnItem> savedItems = returnItemRepository.saveAll(returnItems);
        return orderMapper.toReturnResponse(savedReturn, savedItems);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReturnResponse> getCustomerOrderReturns(Long authenticatedUserId, Long orderId) {
        OrderEntity order = orderRepository.findWithUserByOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));
        if (!order.getUser().getUserId().equals(authenticatedUserId)) {
            throw new OrderOwnershipException("You do not have permission to view returns for this order");
        }
        List<OrderReturn> returns = returnRepository.findByOrder_OrderIdOrderByReturnIdDesc(orderId);
        if (returns.isEmpty()) {
            return List.of();
        }
        List<Long> returnIds = returns.stream().map(OrderReturn::getReturnId).toList();
        Map<Long, List<OrderReturnItem>> itemsByReturn = returnItemRepository.findByOrderReturn_ReturnIdIn(returnIds)
                .stream()
                .collect(Collectors.groupingBy(i -> i.getOrderReturn().getReturnId()));

        return returns.stream()
                .map(r -> orderMapper.toReturnResponse(r, itemsByReturn.getOrDefault(r.getReturnId(), List.of())))
                .toList();
    }

    @Override
    @Transactional
    public ReturnResponse approveReturn(Long adminUserId, Long orderId, Long returnId, AdminReturnDecisionRequest request) {
        OrderReturn orderReturn = returnRepository.findWithLockByReturnIdAndOrderId(returnId, orderId)
                .orElseThrow(() -> new ReturnNotAllowedException("Return request not found with id: " + returnId));
        if (orderReturn.getReturnStatus() != ReturnStatus.REQUESTED && orderReturn.getReturnStatus() != ReturnStatus.UNDER_REVIEW) {
            throw new ReturnNotAllowedException("Return request cannot be approved in status: " + orderReturn.getReturnStatus());
        }
        if (refundRepository.findByOrderReturn_ReturnId(returnId).isPresent()) {
            throw new ReturnNotAllowedException("Refund has already been initiated for return: " + returnId);
        }

        User reviewer = userRepository.findById(adminUserId)
                .orElseThrow(() -> new UserNotFoundException("Reviewer user not found"));
        LocalDateTime now = LocalDateTime.now();

        orderReturn.setReturnStatus(ReturnStatus.APPROVED);
        orderReturn.setReviewedBy(reviewer);
        orderReturn.setReviewedAt(now);
        orderReturn.setAdminNotes(request != null && request.adminNotes() != null ? request.adminNotes().trim() : null);

        List<OrderReturnItem> items = returnItemRepository.findByOrderReturn_ReturnIdOrderByReturnItemIdAsc(returnId);
        BigDecimal totalRefundAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        for (OrderReturnItem item : items) {
            item.setApprovedQuantity(item.getRequestedQuantity());
            BigDecimal lineRefund = item.getUnitRefundAmount()
                    .multiply(item.getApprovedQuantity())
                    .setScale(2, RoundingMode.HALF_UP);
            totalRefundAmount = totalRefundAmount.add(lineRefund);
        }
        returnItemRepository.saveAll(items);
        OrderReturn savedReturn = returnRepository.save(orderReturn);

        OrderEntity order = savedReturn.getOrder();
        if (order.getOrderStatus() == OrderStatus.DELIVERED || order.getOrderStatus() == OrderStatus.SHIPPED) {
            OrderStatus prev = order.getOrderStatus();
            lifecycleValidator.validateTransition(prev, OrderStatus.RETURNED);
            order.setOrderStatus(OrderStatus.RETURNED);
            orderRepository.save(order);

            OrderStatusHistory history = new OrderStatusHistory();
            history.setOrder(order);
            history.setPreviousStatus(prev);
            history.setNewStatus(OrderStatus.RETURNED);
            history.setChangedBy(reviewer);
            history.setChangeReason("Return approved: " + savedReturn.getReturnReference());
            statusHistoryRepository.save(history);
        }

        if (totalRefundAmount.compareTo(BigDecimal.ZERO) > 0) {
            OrderRefund refund = new OrderRefund();
            refund.setRefundReference(OrderReferenceGenerator.generateReference("GL-RFD"));
            refund.setOrder(order);
            refund.setOrderReturn(savedReturn);
            refund.setRefundAmount(totalRefundAmount);
            refund.setRefundReason(RefundReason.PRODUCT_RETURN);
            refund.setRefundStatus(RefundStatus.APPROVED);
            refund.setRefundMethod(RefundMethod.ORIGINAL_PAYMENT_METHOD);
            refund.setInitiatedBy(reviewer);
            refund.setApprovedBy(reviewer);
            refund.setInitiatedAt(now);
            OrderRefund savedRefund = refundRepository.save(refund);

            OrderPaymentIntegrationPort paymentPort = paymentPortProvider.getIfAvailable();
            if (paymentPort != null) {
                OrderPaymentIntegrationPort.RefundInitiationResult result = paymentPort.initiateRefund(
                        order.getOrderId(),
                        savedRefund.getRefundId(),
                        savedRefund.getRefundReference(),
                        savedRefund.getRefundAmount(),
                        savedReturn.getReturnReason()
                );
                if (result != null && result.accepted()) {
                    savedRefund.setRefundStatus(RefundStatus.PROCESSING);
                    savedRefund.setGatewayRefundId(result.gatewayRefundId());
                } else {
                    savedRefund.setRefundStatus(RefundStatus.FAILED);
                    savedRefund.setFailureReason(result != null ? result.message() : "Payment gateway rejected refund initiation");
                }
                refundRepository.save(savedRefund);
            }
        }

        return orderMapper.toReturnResponse(savedReturn, items);
    }

    @Override
    @Transactional
    public ReturnResponse rejectReturn(Long adminUserId, Long orderId, Long returnId, AdminReturnDecisionRequest request) {
        OrderReturn orderReturn = returnRepository.findWithLockByReturnIdAndOrderId(returnId, orderId)
                .orElseThrow(() -> new ReturnNotAllowedException("Return request not found with id: " + returnId));
        if (orderReturn.getReturnStatus() != ReturnStatus.REQUESTED && orderReturn.getReturnStatus() != ReturnStatus.UNDER_REVIEW) {
            throw new ReturnNotAllowedException("Return request cannot be rejected in status: " + orderReturn.getReturnStatus());
        }
        User reviewer = userRepository.findById(adminUserId)
                .orElseThrow(() -> new UserNotFoundException("Reviewer user not found"));

        orderReturn.setReturnStatus(ReturnStatus.REJECTED);
        orderReturn.setReviewedBy(reviewer);
        orderReturn.setReviewedAt(LocalDateTime.now());
        orderReturn.setAdminNotes(request != null && request.adminNotes() != null ? request.adminNotes().trim() : null);

        OrderReturn saved = returnRepository.save(orderReturn);
        List<OrderReturnItem> items = returnItemRepository.findByOrderReturn_ReturnIdOrderByReturnItemIdAsc(returnId);
        return orderMapper.toReturnResponse(saved, items);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RefundResponse> getOrderRefundsForCustomer(Long authenticatedUserId, Long orderId) {
        OrderEntity order = orderRepository.findWithUserByOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));
        if (!order.getUser().getUserId().equals(authenticatedUserId)) {
            throw new OrderOwnershipException("You do not have permission to view refunds for this order");
        }
        return refundRepository.findByOrder_OrderIdOrderByRefundIdDesc(orderId).stream()
                .map(orderMapper::toRefundResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RefundResponse> getOrderRefundsForAdmin(Long orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new OrderNotFoundException("Order not found with id: " + orderId);
        }
        return refundRepository.findByOrder_OrderIdOrderByRefundIdDesc(orderId).stream()
                .map(orderMapper::toRefundResponse)
                .toList();
    }
}
