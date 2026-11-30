package com.goldenlife.backend.modules.order.service.impl;

import com.goldenlife.backend.modules.order.entity.OrderAddress;
import com.goldenlife.backend.modules.order.entity.OrderEntity;
import com.goldenlife.backend.modules.order.entity.OrderItem;
import com.goldenlife.backend.modules.order.entity.OrderStatusHistory;
import com.goldenlife.backend.modules.order.integration.OrderCartIntegrationPort;
import com.goldenlife.backend.modules.order.integration.OrderInventoryReservationPort;
import com.goldenlife.backend.modules.order.repository.OrderAddressRepository;
import com.goldenlife.backend.modules.order.repository.OrderEntityRepository;
import com.goldenlife.backend.modules.order.repository.OrderItemRepository;
import com.goldenlife.backend.modules.order.repository.OrderStatusHistoryRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Isolates transactional persistence for Order creation so external payment calls
 * happen strictly after the database transaction commits.
 */
@Service
public class OrderCreationPersistenceService {

    private final OrderEntityRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderAddressRepository orderAddressRepository;
    private final OrderStatusHistoryRepository statusHistoryRepository;
    private final ObjectProvider<OrderInventoryReservationPort> inventoryPortProvider;
    private final ObjectProvider<OrderCartIntegrationPort> cartPortProvider;

    public OrderCreationPersistenceService(
            OrderEntityRepository orderRepository,
            OrderItemRepository orderItemRepository,
            OrderAddressRepository orderAddressRepository,
            OrderStatusHistoryRepository statusHistoryRepository,
            ObjectProvider<OrderInventoryReservationPort> inventoryPortProvider,
            ObjectProvider<OrderCartIntegrationPort> cartPortProvider
    ) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.orderAddressRepository = orderAddressRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.inventoryPortProvider = inventoryPortProvider;
        this.cartPortProvider = cartPortProvider;
    }

    @Transactional
    public PersistedOrderBundle persistOrderGraph(
            OrderEntity order,
            List<OrderItem> items,
            List<OrderAddress> addresses,
            OrderStatusHistory initialHistory,
            Long sourceCartId
    ) {
        OrderEntity savedOrder = orderRepository.save(order);
        items.forEach(item -> item.setOrder(savedOrder));
        List<OrderItem> savedItems = orderItemRepository.saveAll(items);

        addresses.forEach(address -> address.setOrder(savedOrder));
        List<OrderAddress> savedAddresses = orderAddressRepository.saveAll(addresses);

        initialHistory.setOrder(savedOrder);
        OrderStatusHistory savedHistory = statusHistoryRepository.save(initialHistory);

        OrderInventoryReservationPort inventoryPort = inventoryPortProvider.getIfAvailable();
        if (inventoryPort != null) {
            List<OrderInventoryReservationPort.ReservationLine> reservationLines = savedItems.stream()
                    .map(i -> new OrderInventoryReservationPort.ReservationLine(i.getVariant().getVariantId(), i.getQuantity()))
                    .toList();
            inventoryPort.reserveStockForOrder(savedOrder.getOrderId(), savedOrder.getOrderNumber(), reservationLines);
        }

        OrderCartIntegrationPort cartPort = cartPortProvider.getIfAvailable();
        if (cartPort != null && sourceCartId != null) {
            cartPort.markCartConvertedToOrder(
                    sourceCartId,
                    savedOrder.getUser().getUserId(),
                    savedOrder.getOrderId(),
                    savedOrder.getOrderNumber()
            );
        }

        return new PersistedOrderBundle(savedOrder, savedItems, savedAddresses, List.of(savedHistory));
    }

    public record PersistedOrderBundle(
            OrderEntity order,
            List<OrderItem> items,
            List<OrderAddress> addresses,
            List<OrderStatusHistory> history
    ) {
    }
}
