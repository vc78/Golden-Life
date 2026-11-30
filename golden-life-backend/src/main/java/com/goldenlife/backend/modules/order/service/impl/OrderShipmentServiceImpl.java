package com.goldenlife.backend.modules.order.service.impl;

import com.goldenlife.backend.modules.order.dto.request.CreateShipmentRequest;
import com.goldenlife.backend.modules.order.dto.request.UpdateShipmentStatusRequest;
import com.goldenlife.backend.modules.order.dto.response.ShipmentResponse;
import com.goldenlife.backend.modules.order.entity.OrderEntity;
import com.goldenlife.backend.modules.order.entity.OrderShipment;
import com.goldenlife.backend.modules.order.entity.OrderStatusHistory;
import com.goldenlife.backend.modules.order.enums.OrderStatus;
import com.goldenlife.backend.modules.order.enums.ShipmentStatus;
import com.goldenlife.backend.modules.order.exception.InvalidOrderStatusTransitionException;
import com.goldenlife.backend.modules.order.exception.OrderNotFoundException;
import com.goldenlife.backend.modules.order.exception.OrderOwnershipException;
import com.goldenlife.backend.modules.order.integration.OrderDeliveryIntegrationPort;
import com.goldenlife.backend.modules.order.lifecycle.OrderLifecycleValidator;
import com.goldenlife.backend.modules.order.mapper.OrderMapper;
import com.goldenlife.backend.modules.order.repository.OrderEntityRepository;
import com.goldenlife.backend.modules.order.repository.OrderShipmentRepository;
import com.goldenlife.backend.modules.order.repository.OrderStatusHistoryRepository;
import com.goldenlife.backend.modules.order.service.OrderShipmentService;
import com.goldenlife.backend.modules.order.validation.OrderReferenceGenerator;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderShipmentServiceImpl implements OrderShipmentService {

    private final OrderEntityRepository orderRepository;
    private final OrderShipmentRepository shipmentRepository;
    private final OrderStatusHistoryRepository statusHistoryRepository;
    private final UserRepository userRepository;
    private final OrderLifecycleValidator lifecycleValidator;
    private final OrderMapper orderMapper;
    private final ObjectProvider<OrderDeliveryIntegrationPort> deliveryPortProvider;

    public OrderShipmentServiceImpl(
            OrderEntityRepository orderRepository,
            OrderShipmentRepository shipmentRepository,
            OrderStatusHistoryRepository statusHistoryRepository,
            UserRepository userRepository,
            OrderLifecycleValidator lifecycleValidator,
            OrderMapper orderMapper,
            ObjectProvider<OrderDeliveryIntegrationPort> deliveryPortProvider
    ) {
        this.orderRepository = orderRepository;
        this.shipmentRepository = shipmentRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.userRepository = userRepository;
        this.lifecycleValidator = lifecycleValidator;
        this.orderMapper = orderMapper;
        this.deliveryPortProvider = deliveryPortProvider;
    }

    @Override
    @Transactional
    public ShipmentResponse createShipment(Long adminUserId, Long orderId, CreateShipmentRequest request) {
        OrderEntity order = orderRepository.findWithLockByOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));
        if (order.getOrderStatus() != OrderStatus.CONFIRMED
                && order.getOrderStatus() != OrderStatus.PROCESSING
                && order.getOrderStatus() != OrderStatus.PARTIALLY_SHIPPED) {
            throw new InvalidOrderStatusTransitionException(
                    "Cannot create shipment for order in status: " + order.getOrderStatus()
            );
        }

        User dispatcher = userRepository.findById(adminUserId)
                .orElseThrow(() -> new UserNotFoundException("Dispatcher user not found"));

        OrderShipment shipment = new OrderShipment();
        shipment.setShipmentReference(OrderReferenceGenerator.generateReference("GL-SHP"));
        shipment.setOrder(order);
        shipment.setWarehouseId(request.warehouseId());
        shipment.setShipmentStatus(ShipmentStatus.READY_FOR_DISPATCH);
        shipment.setDeliveryPartner(trimToNull(request.deliveryPartner()));
        shipment.setTrackingNumber(trimToNull(request.trackingNumber()));
        shipment.setTrackingUrl(trimToNull(request.trackingUrl()));
        shipment.setDispatchedBy(dispatcher);
        shipment.setExpectedDeliveryAt(request.expectedDeliveryAt());
        shipment.setDispatchNotes(trimToNull(request.dispatchNotes()));

        return orderMapper.toShipmentResponse(shipmentRepository.save(shipment));
    }

    @Override
    @Transactional
    public ShipmentResponse updateShipmentStatus(
            Long adminUserId,
            Long orderId,
            Long shipmentId,
            UpdateShipmentStatusRequest request
    ) {
        OrderShipment shipment = shipmentRepository.findByShipmentIdAndOrder_OrderId(shipmentId, orderId)
                .orElseThrow(() -> new OrderNotFoundException("Shipment not found with id: " + shipmentId));
        OrderEntity order = orderRepository.findWithLockByOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));
        User actor = userRepository.findById(adminUserId)
                .orElseThrow(() -> new UserNotFoundException("Actor user not found"));

        LocalDateTime now = LocalDateTime.now();
        ShipmentStatus target = request.status();
        shipment.setShipmentStatus(target);

        if (request.trackingNumber() != null) {
            shipment.setTrackingNumber(trimToNull(request.trackingNumber()));
        }
        if (request.trackingUrl() != null) {
            shipment.setTrackingUrl(trimToNull(request.trackingUrl()));
        }
        if (target == ShipmentStatus.DISPATCHED && shipment.getDispatchedAt() == null) {
            shipment.setDispatchedAt(now);
            transitionOrderIfAllowed(order, OrderStatus.SHIPPED, actor, "Shipment dispatched: " + shipment.getShipmentReference());
        } else if (target == ShipmentStatus.DELIVERED) {
            shipment.setDeliveredAt(now);
            shipment.setDeliveredTo(trimToNull(request.deliveredTo()));
            shipment.setDeliveryProofUrl(trimToNull(request.deliveryProofUrl()));
            if (order.getDeliveredAt() == null) {
                order.setDeliveredAt(now);
            }
            transitionOrderIfAllowed(order, OrderStatus.DELIVERED, actor, "Shipment delivered: " + shipment.getShipmentReference());
        } else if (target == ShipmentStatus.DELIVERY_FAILED) {
            shipment.setFailureReason(trimToNull(request.failureReason()));
        }

        return orderMapper.toShipmentResponse(shipmentRepository.save(shipment));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShipmentResponse> getCustomerShipments(Long authenticatedUserId, Long orderId) {
        OrderEntity order = orderRepository.findWithUserByOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));
        if (!order.getUser().getUserId().equals(authenticatedUserId)) {
            throw new OrderOwnershipException("You do not have permission to view shipments for this order");
        }
        return loadAndSyncShipments(orderId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShipmentResponse> getAdminShipments(Long orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new OrderNotFoundException("Order not found with id: " + orderId);
        }
        return loadAndSyncShipments(orderId);
    }

    private List<ShipmentResponse> loadAndSyncShipments(Long orderId) {
        List<OrderShipment> shipments = shipmentRepository.findByOrder_OrderIdOrderByShipmentIdDesc(orderId);
        OrderDeliveryIntegrationPort deliveryPort = deliveryPortProvider.getIfAvailable();
        if (deliveryPort == null) {
            return shipments.stream().map(orderMapper::toShipmentResponse).toList();
        }
        return shipments.stream().map(shipment -> {
            var synced = deliveryPort.fetchLatestShipmentStatus(shipment.getShipmentReference());
            if (synced.isPresent()) {
                var snap = synced.get();
                return new ShipmentResponse(
                        shipment.getShipmentId(),
                        shipment.getShipmentReference(),
                        shipment.getOrder().getOrderId(),
                        shipment.getWarehouseId(),
                        snap.status() != null ? snap.status() : shipment.getShipmentStatus(),
                        snap.deliveryPartner() != null ? snap.deliveryPartner() : shipment.getDeliveryPartner(),
                        snap.trackingNumber() != null ? snap.trackingNumber() : shipment.getTrackingNumber(),
                        snap.trackingUrl() != null ? snap.trackingUrl() : shipment.getTrackingUrl(),
                        snap.deliveredTo() != null ? snap.deliveredTo() : shipment.getDeliveredTo(),
                        snap.deliveryProofUrl() != null ? snap.deliveryProofUrl() : shipment.getDeliveryProofUrl(),
                        snap.failureReason() != null ? snap.failureReason() : shipment.getFailureReason(),
                        shipment.getExpectedDeliveryAt(),
                        shipment.getDispatchedAt(),
                        snap.deliveredAt() != null ? snap.deliveredAt() : shipment.getDeliveredAt()
                );
            }
            return orderMapper.toShipmentResponse(shipment);
        }).toList();
    }

    private void transitionOrderIfAllowed(OrderEntity order, OrderStatus target, User actor, String reason) {
        OrderStatus previous = order.getOrderStatus();
        if (previous == target) {
            return;
        }
        lifecycleValidator.validateTransition(previous, target);
        order.setOrderStatus(target);
        orderRepository.save(order);

        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrder(order);
        history.setPreviousStatus(previous);
        history.setNewStatus(target);
        history.setChangedBy(actor);
        history.setChangeReason(reason);
        statusHistoryRepository.save(history);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
