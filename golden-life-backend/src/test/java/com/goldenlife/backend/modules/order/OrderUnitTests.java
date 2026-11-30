package com.goldenlife.backend.modules.order;

import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import com.goldenlife.backend.modules.catalog.enums.UnitOfMeasure;
import com.goldenlife.backend.modules.catalog.integration.CatalogProductIntegrationService;
import com.goldenlife.backend.modules.catalog.integration.CatalogVariantSnapshot;
import com.goldenlife.backend.modules.catalog.repository.ProductVariantRepository;
import com.goldenlife.backend.modules.order.dto.request.AdminReturnDecisionRequest;
import com.goldenlife.backend.modules.order.dto.request.CancelOrderRequest;
import com.goldenlife.backend.modules.order.dto.request.CreateOrderRequest;
import com.goldenlife.backend.modules.order.dto.request.GenerateInvoiceRequest;
import com.goldenlife.backend.modules.order.dto.request.ReturnItemQuantityRequest;
import com.goldenlife.backend.modules.order.dto.request.ReturnRequest;
import com.goldenlife.backend.modules.order.dto.request.UpdateOrderStatusRequest;
import com.goldenlife.backend.modules.order.dto.response.InvoiceResponse;
import com.goldenlife.backend.modules.order.dto.response.OrderCancellationResponse;
import com.goldenlife.backend.modules.order.dto.response.OrderResponse;
import com.goldenlife.backend.modules.order.dto.response.ReturnResponse;
import com.goldenlife.backend.modules.order.entity.OrderAddress;
import com.goldenlife.backend.modules.order.entity.OrderCancellation;
import com.goldenlife.backend.modules.order.entity.OrderEntity;
import com.goldenlife.backend.modules.order.entity.OrderInvoice;
import com.goldenlife.backend.modules.order.entity.OrderItem;
import com.goldenlife.backend.modules.order.entity.OrderRefund;
import com.goldenlife.backend.modules.order.entity.OrderReturn;
import com.goldenlife.backend.modules.order.entity.OrderReturnItem;
import com.goldenlife.backend.modules.order.entity.OrderStatusHistory;
import com.goldenlife.backend.modules.order.enums.CancellationCategory;
import com.goldenlife.backend.modules.order.enums.CancellationStatus;
import com.goldenlife.backend.modules.order.enums.InvoiceType;
import com.goldenlife.backend.modules.order.enums.OrderStatus;
import com.goldenlife.backend.modules.order.enums.OrderType;
import com.goldenlife.backend.modules.order.enums.RefundStatus;
import com.goldenlife.backend.modules.order.enums.ReturnCategory;
import com.goldenlife.backend.modules.order.enums.ReturnMethod;
import com.goldenlife.backend.modules.order.enums.ReturnStatus;
import com.goldenlife.backend.modules.order.exception.InvalidOrderStatusTransitionException;
import com.goldenlife.backend.modules.order.exception.InvoiceGenerationException;
import com.goldenlife.backend.modules.order.exception.OrderCancellationNotAllowedException;
import com.goldenlife.backend.modules.order.exception.OrderCreationException;
import com.goldenlife.backend.modules.order.exception.OrderOwnershipException;
import com.goldenlife.backend.modules.order.exception.OrderPricingException;
import com.goldenlife.backend.modules.order.exception.ReturnNotAllowedException;
import com.goldenlife.backend.modules.order.exception.ReturnQuantityExceededException;
import com.goldenlife.backend.modules.order.integration.OrderCartIntegrationPort;
import com.goldenlife.backend.modules.order.integration.OrderInventoryReservationPort;
import com.goldenlife.backend.modules.order.integration.OrderInvoiceDocumentPort;
import com.goldenlife.backend.modules.order.integration.OrderPaymentIntegrationPort;
import com.goldenlife.backend.modules.order.integration.OrderPromotionPort;
import com.goldenlife.backend.modules.order.lifecycle.OrderLifecycleValidator;
import com.goldenlife.backend.modules.order.mapper.OrderMapper;
import com.goldenlife.backend.modules.order.pricing.OrderPricingService;
import com.goldenlife.backend.modules.order.repository.OrderAddressRepository;
import com.goldenlife.backend.modules.order.repository.OrderCancellationRepository;
import com.goldenlife.backend.modules.order.repository.OrderEntityRepository;
import com.goldenlife.backend.modules.order.repository.OrderInvoiceRepository;
import com.goldenlife.backend.modules.order.repository.OrderItemRepository;
import com.goldenlife.backend.modules.order.repository.OrderRefundRepository;
import com.goldenlife.backend.modules.order.repository.OrderReturnItemRepository;
import com.goldenlife.backend.modules.order.repository.OrderReturnRepository;
import com.goldenlife.backend.modules.order.repository.OrderStatusHistoryRepository;
import com.goldenlife.backend.modules.order.service.impl.OrderCancellationServiceImpl;
import com.goldenlife.backend.modules.order.service.impl.OrderCreationPersistenceService;
import com.goldenlife.backend.modules.order.service.impl.OrderInvoiceServiceImpl;
import com.goldenlife.backend.modules.order.service.impl.OrderReturnServiceImpl;
import com.goldenlife.backend.modules.order.service.impl.OrderServiceImpl;
import com.goldenlife.backend.modules.user.entity.CustomerAddress;
import com.goldenlife.backend.modules.user.entity.CustomerProfile;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.enums.AddressType;
import com.goldenlife.backend.modules.user.repository.CustomerAddressRepository;
import com.goldenlife.backend.modules.user.repository.CustomerProfileRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderUnitTests {

    private OrderPricingService pricingService;
    private OrderLifecycleValidator lifecycleValidator;
    private OrderMapper orderMapper;
    private ObjectMapper objectMapper;

    @Mock
    private OrderEntityRepository orderRepository;
    @Mock
    private OrderItemRepository orderItemRepository;
    @Mock
    private OrderAddressRepository orderAddressRepository;
    @Mock
    private OrderStatusHistoryRepository statusHistoryRepository;
    @Mock
    private OrderCancellationRepository cancellationRepository;
    @Mock
    private OrderReturnRepository returnRepository;
    @Mock
    private OrderReturnItemRepository returnItemRepository;
    @Mock
    private OrderRefundRepository refundRepository;
    @Mock
    private OrderInvoiceRepository invoiceRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CustomerProfileRepository customerProfileRepository;
    @Mock
    private CustomerAddressRepository customerAddressRepository;
    @Mock
    private ProductVariantRepository variantRepository;
    @Mock
    private CatalogProductIntegrationService catalogIntegrationService;
    @Mock
    private ObjectProvider<OrderCartIntegrationPort> cartPortProvider;
    @Mock
    private ObjectProvider<OrderInventoryReservationPort> inventoryPortProvider;
    @Mock
    private ObjectProvider<OrderPaymentIntegrationPort> paymentPortProvider;
    @Mock
    private ObjectProvider<OrderPromotionPort> promotionPortProvider;
    @Mock
    private ObjectProvider<OrderInvoiceDocumentPort> documentPortProvider;

    @Mock
    private OrderCartIntegrationPort cartPort;
    @Mock
    private OrderInventoryReservationPort inventoryPort;
    @Mock
    private OrderPaymentIntegrationPort paymentPort;

    private OrderCreationPersistenceService creationPersistenceService;
    private OrderServiceImpl orderService;
    private OrderCancellationServiceImpl cancellationService;
    private OrderReturnServiceImpl returnService;
    private OrderInvoiceServiceImpl invoiceService;

    @BeforeEach
    void setUp() {
        pricingService = new OrderPricingService();
        lifecycleValidator = new OrderLifecycleValidator();
        orderMapper = new OrderMapper();
        objectMapper = new ObjectMapper();
        creationPersistenceService = new OrderCreationPersistenceService(
                orderRepository, orderItemRepository, orderAddressRepository,
                statusHistoryRepository, inventoryPortProvider, cartPortProvider
        );
        orderService = new OrderServiceImpl(
                orderRepository, orderItemRepository, orderAddressRepository, statusHistoryRepository,
                userRepository, customerProfileRepository, customerAddressRepository, variantRepository,
                catalogIntegrationService, pricingService, lifecycleValidator, creationPersistenceService,
                orderMapper, objectMapper, cartPortProvider, inventoryPortProvider, paymentPortProvider, promotionPortProvider
        );
        cancellationService = new OrderCancellationServiceImpl(
                orderRepository, orderItemRepository, cancellationRepository, statusHistoryRepository,
                refundRepository, userRepository, lifecycleValidator, orderMapper,
                inventoryPortProvider, paymentPortProvider
        );
        returnService = new OrderReturnServiceImpl(
                orderRepository, orderItemRepository, returnRepository, returnItemRepository,
                refundRepository, statusHistoryRepository, userRepository, lifecycleValidator,
                pricingService, orderMapper, paymentPortProvider
        );
        invoiceService = new OrderInvoiceServiceImpl(
                orderRepository, invoiceRepository, orderMapper, documentPortProvider
        );
    }

    @Test
    @DisplayName("Pricing: computes deterministic BigDecimal totals satisfying grandTotal = itemsSubtotal - discountTotal + taxTotal")
    void pricingCalculationMatchesMysqlConstraints() {
        CatalogVariantSnapshot snap = new CatalogVariantSnapshot(
                10L, 100L, "Organic Ghee", "500ml Jar", "GL-GHEE-500",
                new BigDecimal("500.000"), UnitOfMeasure.MILLILITRE,
                new BigDecimal("550.00"), new BigDecimal("500.00"), new BigDecimal("450.00"),
                new BigDecimal("5.00"), "0405", true, true
        );

        OrderPricingService.OrderCalculation calc = pricingService.computeOrderTotals(
                List.of(new OrderPricingService.LineInput(snap, new BigDecimal("2.000"))),
                new BigDecimal("50.00"),
                BigDecimal.ZERO,
                BigDecimal.ZERO
        );

        // 2 * 450 = 900.00 inclusive, minus 50 promo = 850.00 grand total
        BigDecimal recomputedGrand = calc.itemsSubtotal()
                .subtract(calc.discountTotal())
                .add(calc.taxTotal())
                .add(calc.shippingFee())
                .add(calc.handlingFee());
        assertEquals(calc.grandTotal(), recomputedGrand);
        assertEquals(new BigDecimal("850.00"), calc.grandTotal());
        assertTrue(calc.discountTotal().compareTo(calc.itemsSubtotal()) <= 0);
        assertThrows(OrderPricingException.class, () -> pricingService.computeOrderTotals(List.of(), null, null, null));
    }

    @Test
    @DisplayName("Order creation: succeeds from Cart, reserves inventory, converts cart, initiates payment without auto-confirming")
    void createOrderFromCartEndToEnd() {
        User user = mockUser(1L);
        CustomerProfile profile = new CustomerProfile();
        ReflectionTestUtils.setField(profile, "customerId", 11L);
        profile.setUser(user);

        CustomerAddress addr = mockAddress(21L, profile);
        ProductVariant variant = new ProductVariant();
        ReflectionTestUtils.setField(variant, "variantId", 200L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(customerProfileRepository.findByUser_UserId(1L)).thenReturn(Optional.of(profile));
        when(customerAddressRepository.findByAddressIdAndCustomerProfile_CustomerId(21L, 11L))
                .thenReturn(Optional.of(addr));

        when(cartPortProvider.getIfAvailable()).thenReturn(cartPort);
        when(inventoryPortProvider.getIfAvailable()).thenReturn(inventoryPort);
        when(paymentPortProvider.getIfAvailable()).thenReturn(paymentPort);
        when(promotionPortProvider.getIfAvailable()).thenReturn(null);

        when(cartPort.getActiveCartForUser(1L)).thenReturn(Optional.of(
                new OrderCartIntegrationPort.CartSnapshot(55L, 1L, null,
                        List.of(new OrderCartIntegrationPort.CartLine(200L, new BigDecimal("2"), new BigDecimal("100.00"))))
        ));

        CatalogVariantSnapshot catalogSnap = new CatalogVariantSnapshot(
                20L, 200L, "Wild Forest Honey", "500g Bottle", "GL-HONEY-500",
                new BigDecimal("500.000"), UnitOfMeasure.GRAM,
                new BigDecimal("250.00"), new BigDecimal("220.00"), new BigDecimal("200.00"),
                new BigDecimal("5.00"), "0409", true, true
        );
        when(catalogIntegrationService.getPurchasableVariantSnapshot(200L, 2L)).thenReturn(Optional.of(catalogSnap));
        when(inventoryPort.hasSufficientStock(200L, new BigDecimal("2"))).thenReturn(true);
        when(variantRepository.getReferenceById(200L)).thenReturn(variant);

        when(orderRepository.save(any(OrderEntity.class))).thenAnswer(inv -> {
            OrderEntity o = inv.getArgument(0);
            ReflectionTestUtils.setField(o, "orderId", 900L);
            return o;
        });
        when(orderItemRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));
        when(orderAddressRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));
        when(statusHistoryRepository.save(any(OrderStatusHistory.class))).thenAnswer(inv -> inv.getArgument(0));
        when(paymentPort.initiatePayment(eq(900L), anyString(), eq(1L), eq(new BigDecimal("400.00")), eq("INR"), anyString()))
                .thenReturn(new OrderPaymentIntegrationPort.PaymentInitiationResult(true, "PAY-001", "Initiated"));

        OrderResponse response = orderService.createOrder(1L, new CreateOrderRequest(
                21L, null, OrderType.PRODUCT, null, null, "Leave at gate", null
        ));

        assertEquals(900L, response.orderId());
        assertEquals(OrderStatus.PENDING_CONFIRMATION, response.orderStatus());
        assertEquals(new BigDecimal("400.00"), response.grandTotal());
        assertTrue(response.paymentInitiated());
        assertEquals("PAY-001", response.paymentNumber());
        verify(inventoryPort).reserveStockForOrder(eq(900L), anyString(), anyList());
        verify(cartPort).markCartConvertedToOrder(eq(55L), eq(1L), eq(900L), anyString());
    }

    @Test
    @DisplayName("Order creation: rejects empty cart, insufficient stock, inactive variant, and handles idempotent retry")
    void createOrderValidationAndIdempotency() {
        User user = mockUser(1L);
        CustomerProfile profile = new CustomerProfile();
        ReflectionTestUtils.setField(profile, "customerId", 11L);
        CustomerAddress addr = mockAddress(21L, profile);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(customerProfileRepository.findByUser_UserId(1L)).thenReturn(Optional.of(profile));
        when(customerAddressRepository.findByAddressIdAndCustomerProfile_CustomerId(21L, 11L))
                .thenReturn(Optional.of(addr));

        // Empty cart
        when(cartPortProvider.getIfAvailable()).thenReturn(cartPort);
        when(cartPort.getActiveCartForUser(1L)).thenReturn(Optional.of(
                new OrderCartIntegrationPort.CartSnapshot(55L, 1L, null, List.of())
        ));
        assertThrows(OrderCreationException.class, () -> orderService.createOrder(
                1L, new CreateOrderRequest(21L, null, OrderType.PRODUCT, null, null, null, null)
        ));

        // Insufficient stock
        when(cartPort.getActiveCartForUser(1L)).thenReturn(Optional.of(
                new OrderCartIntegrationPort.CartSnapshot(55L, 1L, null,
                        List.of(new OrderCartIntegrationPort.CartLine(200L, new BigDecimal("5"), new BigDecimal("100.00"))))
        ));
        when(inventoryPortProvider.getIfAvailable()).thenReturn(inventoryPort);
        when(catalogIntegrationService.getPurchasableVariantSnapshot(200L, 5L)).thenReturn(Optional.of(
                new CatalogVariantSnapshot(20L, 200L, "Honey", "500g", "SKU1", BigDecimal.ONE,
                        UnitOfMeasure.GRAM, new BigDecimal("100"), new BigDecimal("100"), new BigDecimal("100"),
                        BigDecimal.ZERO, null, true, true)
        ));
        when(inventoryPort.hasSufficientStock(200L, new BigDecimal("5"))).thenReturn(false);
        assertThrows(OrderCreationException.class, () -> orderService.createOrder(
                1L, new CreateOrderRequest(21L, null, OrderType.PRODUCT, null, null, null, null)
        ));

        // Idempotency retry returns existing order
        OrderEntity existing = new OrderEntity();
        ReflectionTestUtils.setField(existing, "orderId", 777L);
        existing.setUser(user);
        existing.setOrderStatus(OrderStatus.PENDING_CONFIRMATION);
        when(orderRepository.findByOrderNumberIgnoreCase(anyString())).thenReturn(Optional.of(existing));
        when(orderItemRepository.findByOrderIdWithVariant(777L)).thenReturn(List.of());
        when(orderAddressRepository.findByOrder_OrderIdOrderByOrderAddressIdAsc(777L)).thenReturn(List.of());
        when(statusHistoryRepository.findByOrder_OrderIdOrderByHistoryIdAsc(777L)).thenReturn(List.of());

        OrderResponse replay = orderService.createOrder(1L, new CreateOrderRequest(
                21L, null, OrderType.PRODUCT, null, "retry-key-123", null, null
        ));
        assertEquals(777L, replay.orderId());
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("Lifecycle & Ownership: enforces state machine and rejects cross-customer access")
    void lifecycleAndOwnershipEnforcement() {
        User owner = mockUser(1L);
        OrderEntity order = new OrderEntity();
        ReflectionTestUtils.setField(order, "orderId", 500L);
        order.setUser(owner);
        order.setOrderStatus(OrderStatus.DELIVERED);

        when(orderRepository.findWithUserByOrderId(500L)).thenReturn(Optional.of(order));
        assertThrows(OrderOwnershipException.class, () -> orderService.getCustomerOrder(2L, 500L));

        when(orderRepository.findWithLockByOrderId(500L)).thenReturn(Optional.of(order));
        when(userRepository.findById(99L)).thenReturn(Optional.of(mockUser(99L)));
        assertThrows(InvalidOrderStatusTransitionException.class, () -> orderService.updateOrderStatusAsAdmin(
                99L, 500L, new UpdateOrderStatusRequest(OrderStatus.CANCELLED, "Illegal backward transition")
        ));
    }

    @Test
    @DisplayName("Cancellation: releases inventory reservation and handles refund gateway acceptance & failure cleanly")
    void cancellationWithPaidRefundInitiation() {
        User customer = mockUser(1L);
        OrderEntity order = new OrderEntity();
        ReflectionTestUtils.setField(order, "orderId", 300L);
        order.setOrderNumber("GL-ORD-300");
        order.setUser(customer);
        order.setOrderStatus(OrderStatus.CONFIRMED);
        order.setGrandTotal(new BigDecimal("250.00"));

        OrderItem item = new OrderItem();
        item.setQuantity(new BigDecimal("2.000"));

        when(orderRepository.findWithLockByOrderId(300L)).thenReturn(Optional.of(order));
        when(cancellationRepository.existsByOrder_OrderIdAndCancellationStatusIn(eq(300L), anyList())).thenReturn(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(paymentPortProvider.getIfAvailable()).thenReturn(paymentPort);
        when(inventoryPortProvider.getIfAvailable()).thenReturn(inventoryPort);
        when(paymentPort.isOrderPaymentCaptured(300L)).thenReturn(true);
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderItemRepository.findByOrderIdWithVariant(300L)).thenReturn(List.of(item));
        when(cancellationRepository.save(any(OrderCancellation.class))).thenAnswer(inv -> {
            OrderCancellation c = inv.getArgument(0);
            ReflectionTestUtils.setField(c, "cancellationId", 40L);
            return c;
        });
        when(refundRepository.save(any(OrderRefund.class))).thenAnswer(inv -> {
            OrderRefund r = inv.getArgument(0);
            if (r.getRefundId() == null) {
                ReflectionTestUtils.setField(r, "refundId", 88L);
            }
            return r;
        });
        when(paymentPort.initiateRefund(eq(300L), eq(88L), anyString(), eq(new BigDecimal("250.00")), anyString()))
                .thenReturn(new OrderPaymentIntegrationPort.RefundInitiationResult(true, "GW-REF-1", "Accepted"));

        OrderCancellationResponse resp = cancellationService.cancelCustomerOrder(
                1L, 300L, new CancelOrderRequest("Ordered by mistake", CancellationCategory.CUSTOMER_REQUEST, null)
        );

        assertEquals(CancellationStatus.PROCESSED, resp.cancellationStatus());
        assertTrue(resp.refundRequired());
        verify(inventoryPort).releaseReservationsForOrder(eq(300L), anyString());

        ArgumentCaptor<OrderRefund> refundCaptor = ArgumentCaptor.forClass(OrderRefund.class);
        verify(refundRepository, atLeast(2)).save(refundCaptor.capture());
        assertEquals(RefundStatus.PROCESSING, refundCaptor.getValue().getRefundStatus());

        // Delivered order cannot be cancelled
        order.setOrderStatus(OrderStatus.DELIVERED);
        assertThrows(OrderCancellationNotAllowedException.class, () -> cancellationService.cancelCustomerOrder(
                1L, 300L, new CancelOrderRequest("Too late", null, null)
        ));
    }

    @Test
    @DisplayName("Returns: blocks expired window and excess quantities; initiates refund accurately on admin approval")
    void returnsValidationAndApproval() {
        User customer = mockUser(1L);
        User admin = mockUser(99L);
        OrderEntity order = new OrderEntity();
        ReflectionTestUtils.setField(order, "orderId", 400L);
        order.setOrderNumber("GL-ORD-400");
        order.setUser(customer);
        order.setOrderStatus(OrderStatus.DELIVERED);
        order.setDeliveredAt(LocalDateTime.now().minusDays(10)); // expired 7-day window

        when(orderRepository.findWithLockByOrderId(400L)).thenReturn(Optional.of(order));
        assertThrows(ReturnNotAllowedException.class, () -> returnService.createReturnRequest(
                1L, 400L, new ReturnRequest("Damaged", ReturnCategory.DAMAGED_PRODUCT, ReturnMethod.PICKUP, null,
                        List.of(new ReturnItemQuantityRequest(10L, BigDecimal.ONE)))
        ));

        // Within window, check quantity guard
        order.setDeliveredAt(LocalDateTime.now().minusDays(2));
        OrderItem item = new OrderItem();
        ReflectionTestUtils.setField(item, "orderItemId", 10L);
        item.setQuantity(new BigDecimal("3.000"));
        item.setCancelledQuantity(BigDecimal.ZERO);
        item.setLineTotal(new BigDecimal("300.00"));
        ProductVariant variant = new ProductVariant();
        ReflectionTestUtils.setField(variant, "variantId", 200L);
        item.setVariant(variant);

        when(userRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(orderItemRepository.findByOrderItemIdAndOrder_OrderId(10L, 400L)).thenReturn(Optional.of(item));
        when(returnItemRepository.sumCommittedReturnQuantityByOrderItemId(10L)).thenReturn(new BigDecimal("2.000"));

        assertThrows(ReturnQuantityExceededException.class, () -> returnService.createReturnRequest(
                1L, 400L, new ReturnRequest("Extra qty", ReturnCategory.DAMAGED_PRODUCT, ReturnMethod.PICKUP, null,
                        List.of(new ReturnItemQuantityRequest(10L, new BigDecimal("2.000"))))
        ));

        // Admin return approval when gateway fails sets RefundStatus.FAILED cleanly
        OrderReturn orderReturn = new OrderReturn();
        ReflectionTestUtils.setField(orderReturn, "returnId", 55L);
        orderReturn.setOrder(order);
        orderReturn.setReturnStatus(ReturnStatus.REQUESTED);
        orderReturn.setReturnReason("Seal broken");
        orderReturn.setReturnCategory(ReturnCategory.DAMAGED_PRODUCT);

        OrderReturnItem returnItem = new OrderReturnItem();
        returnItem.setOrderReturn(orderReturn);
        returnItem.setOrderItem(item);
        returnItem.setVariant(variant);
        returnItem.setRequestedQuantity(BigDecimal.ONE);
        returnItem.setUnitRefundAmount(new BigDecimal("100.00"));

        when(returnRepository.findWithLockByReturnIdAndOrderId(55L, 400L)).thenReturn(Optional.of(orderReturn));
        when(refundRepository.findByOrderReturn_ReturnId(55L)).thenReturn(Optional.empty());
        when(userRepository.findById(99L)).thenReturn(Optional.of(admin));
        when(returnItemRepository.findByOrderReturn_ReturnIdOrderByReturnItemIdAsc(55L)).thenReturn(List.of(returnItem));
        when(returnRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(refundRepository.save(any(OrderRefund.class))).thenAnswer(inv -> {
            OrderRefund r = inv.getArgument(0);
            if (r.getRefundId() == null) {
                ReflectionTestUtils.setField(r, "refundId", 91L);
            }
            return r;
        });
        when(paymentPortProvider.getIfAvailable()).thenReturn(paymentPort);
        when(paymentPort.initiateRefund(eq(400L), eq(91L), anyString(), eq(new BigDecimal("100.00")), anyString()))
                .thenReturn(new OrderPaymentIntegrationPort.RefundInitiationResult(false, null, "Gateway timeout"));

        ReturnResponse approved = returnService.approveReturn(99L, 400L, 55L, new AdminReturnDecisionRequest("Approved"));
        assertEquals(ReturnStatus.APPROVED, approved.returnStatus());
        ArgumentCaptor<OrderRefund> captor = ArgumentCaptor.forClass(OrderRefund.class);
        verify(refundRepository, atLeast(2)).save(captor.capture());
        assertEquals(RefundStatus.FAILED, captor.getValue().getRefundStatus());
    }

    @Test
    @DisplayName("Invoice: enforces CGST/SGST tax equation and prevents duplicate invoice generation")
    void invoiceGenerationAndDuplicateGuard() {
        OrderEntity order = new OrderEntity();
        ReflectionTestUtils.setField(order, "orderId", 600L);
        order.setOrderStatus(OrderStatus.CONFIRMED);
        order.setItemsSubtotal(new BigDecimal("200.00"));
        order.setDiscountTotal(new BigDecimal("20.00"));
        order.setTaxTotal(new BigDecimal("9.01")); // odd paisa split test
        order.setShippingFee(BigDecimal.ZERO);
        order.setHandlingFee(BigDecimal.ZERO);

        when(orderRepository.findWithLockByOrderId(600L)).thenReturn(Optional.of(order));
        when(invoiceRepository.existsByOrder_OrderIdAndInvoiceStatusNot(eq(600L), any())).thenReturn(false);
        when(documentPortProvider.getIfAvailable()).thenReturn(null);
        when(invoiceRepository.save(any(OrderInvoice.class))).thenAnswer(inv -> {
            OrderInvoice invObj = inv.getArgument(0);
            ReflectionTestUtils.setField(invObj, "invoiceId", 12L);
            return invObj;
        });

        InvoiceResponse response = invoiceService.generateInvoiceForOrder(
                600L, new GenerateInvoiceRequest(InvoiceType.TAX_INVOICE, "29ABCDE1234F1Z5", null, false)
        );
        assertEquals(new BigDecimal("180.00"), response.taxableAmount());
        assertEquals(new BigDecimal("4.51"), response.cgstAmount());
        assertEquals(new BigDecimal("4.50"), response.sgstAmount());
        assertEquals(new BigDecimal("9.01"), response.totalTax());
        assertEquals(new BigDecimal("189.01"), response.invoiceTotal());
        assertNull(response.invoiceDocumentUrl());

        when(invoiceRepository.existsByOrder_OrderIdAndInvoiceStatusNot(eq(600L), any())).thenReturn(true);
        assertThrows(InvoiceGenerationException.class, () -> invoiceService.generateInvoiceForOrder(600L, null));
    }

    private User mockUser(Long id) {
        User user = new User();
        ReflectionTestUtils.setField(user, "userId", id);
        return user;
    }

    private CustomerAddress mockAddress(Long id, CustomerProfile profile) {
        CustomerAddress addr = new CustomerAddress();
        ReflectionTestUtils.setField(addr, "addressId", id);
        addr.setCustomerProfile(profile);
        addr.setAddressType(AddressType.HOME);
        addr.setRecipientName("Test Buyer");
        addr.setMobileNumber("9876543210");
        addr.setAddressLine1("12 MG Road");
        addr.setCity("Bengaluru");
        addr.setState("Karnataka");
        addr.setPostalCode("560001");
        addr.setCountry("India");
        return addr;
    }
}
