package com.goldenlife.backend.modules.order.service.impl;

import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import com.goldenlife.backend.modules.catalog.integration.CatalogProductIntegrationService;
import com.goldenlife.backend.modules.catalog.integration.CatalogVariantSnapshot;
import com.goldenlife.backend.modules.catalog.repository.ProductVariantRepository;
import com.goldenlife.backend.modules.order.constants.OrderConstants;
import com.goldenlife.backend.modules.order.dto.request.CreateOrderRequest;
import com.goldenlife.backend.modules.order.dto.request.OrderLineRequest;
import com.goldenlife.backend.modules.order.dto.request.OrderSearchRequest;
import com.goldenlife.backend.modules.order.dto.request.UpdateOrderStatusRequest;
import com.goldenlife.backend.modules.order.dto.response.OrderPagedResponse;
import com.goldenlife.backend.modules.order.dto.response.OrderResponse;
import com.goldenlife.backend.modules.order.dto.response.OrderSummaryResponse;
import com.goldenlife.backend.modules.order.entity.OrderAddress;
import com.goldenlife.backend.modules.order.entity.OrderEntity;
import com.goldenlife.backend.modules.order.entity.OrderItem;
import com.goldenlife.backend.modules.order.entity.OrderStatusHistory;
import com.goldenlife.backend.modules.order.enums.OrderAddressType;
import com.goldenlife.backend.modules.order.enums.OrderStatus;
import com.goldenlife.backend.modules.order.enums.OrderType;
import com.goldenlife.backend.modules.order.exception.OrderCreationException;
import com.goldenlife.backend.modules.order.exception.OrderNotFoundException;
import com.goldenlife.backend.modules.order.exception.OrderOwnershipException;
import com.goldenlife.backend.modules.order.exception.OrderPricingException;
import com.goldenlife.backend.modules.order.integration.OrderCartIntegrationPort;
import com.goldenlife.backend.modules.order.integration.OrderInventoryReservationPort;
import com.goldenlife.backend.modules.order.integration.OrderPaymentIntegrationPort;
import com.goldenlife.backend.modules.order.integration.OrderPromotionPort;
import com.goldenlife.backend.modules.order.lifecycle.OrderLifecycleValidator;
import com.goldenlife.backend.modules.order.mapper.OrderMapper;
import com.goldenlife.backend.modules.order.pricing.OrderPricingService;
import com.goldenlife.backend.modules.order.repository.OrderAddressRepository;
import com.goldenlife.backend.modules.order.repository.OrderEntityRepository;
import com.goldenlife.backend.modules.order.repository.OrderItemRepository;
import com.goldenlife.backend.modules.order.repository.OrderStatusHistoryRepository;
import com.goldenlife.backend.modules.order.service.OrderService;
import com.goldenlife.backend.modules.order.validation.OrderReferenceGenerator;
import com.goldenlife.backend.modules.order.validation.OrderSpecifications;
import com.goldenlife.backend.modules.user.entity.CustomerAddress;
import com.goldenlife.backend.modules.user.entity.CustomerProfile;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.repository.CustomerAddressRepository;
import com.goldenlife.backend.modules.user.repository.CustomerProfileRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderEntityRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderAddressRepository orderAddressRepository;
    private final OrderStatusHistoryRepository statusHistoryRepository;
    private final UserRepository userRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final CustomerAddressRepository customerAddressRepository;
    private final ProductVariantRepository variantRepository;
    private final CatalogProductIntegrationService catalogIntegrationService;
    private final OrderPricingService pricingService;
    private final OrderLifecycleValidator lifecycleValidator;
    private final OrderCreationPersistenceService creationPersistenceService;
    private final OrderMapper orderMapper;
    private final ObjectMapper objectMapper;
    private final ObjectProvider<OrderCartIntegrationPort> cartPortProvider;
    private final ObjectProvider<OrderInventoryReservationPort> inventoryPortProvider;
    private final ObjectProvider<OrderPaymentIntegrationPort> paymentPortProvider;
    private final ObjectProvider<OrderPromotionPort> promotionPortProvider;

    public OrderServiceImpl(
            OrderEntityRepository orderRepository,
            OrderItemRepository orderItemRepository,
            OrderAddressRepository orderAddressRepository,
            OrderStatusHistoryRepository statusHistoryRepository,
            UserRepository userRepository,
            CustomerProfileRepository customerProfileRepository,
            CustomerAddressRepository customerAddressRepository,
            ProductVariantRepository variantRepository,
            CatalogProductIntegrationService catalogIntegrationService,
            OrderPricingService pricingService,
            OrderLifecycleValidator lifecycleValidator,
            OrderCreationPersistenceService creationPersistenceService,
            OrderMapper orderMapper,
            ObjectMapper objectMapper,
            ObjectProvider<OrderCartIntegrationPort> cartPortProvider,
            ObjectProvider<OrderInventoryReservationPort> inventoryPortProvider,
            ObjectProvider<OrderPaymentIntegrationPort> paymentPortProvider,
            ObjectProvider<OrderPromotionPort> promotionPortProvider
    ) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.orderAddressRepository = orderAddressRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.userRepository = userRepository;
        this.customerProfileRepository = customerProfileRepository;
        this.customerAddressRepository = customerAddressRepository;
        this.variantRepository = variantRepository;
        this.catalogIntegrationService = catalogIntegrationService;
        this.pricingService = pricingService;
        this.lifecycleValidator = lifecycleValidator;
        this.creationPersistenceService = creationPersistenceService;
        this.orderMapper = orderMapper;
        this.objectMapper = objectMapper;
        this.cartPortProvider = cartPortProvider;
        this.inventoryPortProvider = inventoryPortProvider;
        this.paymentPortProvider = paymentPortProvider;
        this.promotionPortProvider = promotionPortProvider;
    }

    @Override
    public OrderResponse createOrder(Long authenticatedUserId, CreateOrderRequest request) {
        // 1. Idempotency check (scoped by authenticated user)
        String orderNumber = OrderReferenceGenerator.generateOrderNumber(authenticatedUserId, request.idempotencyKey());
        if (request.idempotencyKey() != null && !request.idempotencyKey().isBlank()) {
            var existingOpt = orderRepository.findByOrderNumberIgnoreCase(orderNumber);
            if (existingOpt.isPresent()) {
                OrderEntity existing = existingOpt.get();
                if (!existing.getUser().getUserId().equals(authenticatedUserId)) {
                    throw new OrderOwnershipException("Order does not belong to the authenticated customer");
                }
                return loadFullOrderResponse(existing, false, null);
            }
        }

        // 2. Load customer & owned shipping/billing addresses
        User customer = userRepository.findById(authenticatedUserId)
                .orElseThrow(() -> new UserNotFoundException("Authenticated customer not found"));
        CustomerProfile profile = customerProfileRepository.findByUser_UserId(authenticatedUserId)
                .orElseThrow(() -> new OrderCreationException("Customer profile is required before placing an order"));

        CustomerAddress shippingSource = customerAddressRepository
                .findByAddressIdAndCustomerProfile_CustomerId(request.shippingAddressId(), profile.getCustomerId())
                .orElseThrow(() -> new OrderOwnershipException("Shipping address not found or does not belong to you"));

        CustomerAddress billingSource = request.billingAddressId() != null
                ? customerAddressRepository
                .findByAddressIdAndCustomerProfile_CustomerId(request.billingAddressId(), profile.getCustomerId())
                .orElseThrow(() -> new OrderOwnershipException("Billing address not found or does not belong to you"))
                : shippingSource;

        // 3. Resolve checkout lines from active Cart integration (preferred) or validated request items
        ResolvedCheckoutSource checkoutSource = resolveCheckoutItems(authenticatedUserId, request);

        // 4. Revalidate product/variant availability & fetch authoritative Catalog pricing
        List<OrderPricingService.LineInput> priceInputs = new ArrayList<>(checkoutSource.lines().size());
        OrderInventoryReservationPort inventoryPort = inventoryPortProvider.getIfAvailable();

        for (OrderLineRequest line : checkoutSource.lines()) {
            long wholeUnits = toCatalogPricingUnits(line.quantity());
            CatalogVariantSnapshot snapshot = catalogIntegrationService
                    .getPurchasableVariantSnapshot(line.variantId(), wholeUnits)
                    .orElseThrow(() -> new OrderCreationException("Variant not found with id: " + line.variantId()));
            if (!snapshot.availableForPurchase()) {
                throw new OrderCreationException("Variant is not available for purchase: " + snapshot.sku());
            }
            if (inventoryPort != null && !inventoryPort.hasSufficientStock(line.variantId(), line.quantity())) {
                throw new OrderCreationException("Insufficient inventory for SKU: " + snapshot.sku());
            }
            priceInputs.add(new OrderPricingService.LineInput(snapshot, line.quantity()));
        }

        // 5. Compute optional promotional discount and deterministic order totals
        BigDecimal promoDiscount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        OrderPromotionPort promotionPort = promotionPortProvider.getIfAvailable();
        String couponCode = checkoutSource.couponCode() != null ? checkoutSource.couponCode() : trimToNull(request.couponCode());
        if (promotionPort != null && couponCode != null) {
            BigDecimal estimatedSubtotal = priceInputs.stream()
                    .map(i -> i.snapshot().effectivePrice().multiply(i.quantity()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .setScale(2, RoundingMode.HALF_UP);
            promoDiscount = promotionPort.calculatePromoDiscount(authenticatedUserId, couponCode, estimatedSubtotal);
        }

        OrderPricingService.OrderCalculation calculation = pricingService.computeOrderTotals(
                priceInputs, promoDiscount, BigDecimal.ZERO, BigDecimal.ZERO
        );

        // 6. Build immutable Order, OrderItems, OrderAddresses, and initial StatusHistory
        OrderEntity order = new OrderEntity();
        order.setOrderNumber(orderNumber);
        order.setUser(customer);
        order.setOrderType(request.orderType() != null ? request.orderType() : OrderType.PRODUCT);
        order.setOrderStatus(OrderStatus.PENDING_CONFIRMATION);
        order.setCurrencyCode(OrderConstants.DEFAULT_CURRENCY_CODE);
        order.setItemsSubtotal(calculation.itemsSubtotal());
        order.setDiscountTotal(calculation.discountTotal());
        order.setTaxTotal(calculation.taxTotal());
        order.setShippingFee(calculation.shippingFee());
        order.setHandlingFee(calculation.handlingFee());
        order.setGrandTotal(calculation.grandTotal());
        order.setCustomerNotes(trimToNull(request.customerNotes()));
        order.setPlacedAt(LocalDateTime.now());

        List<OrderItem> orderItems = new ArrayList<>(priceInputs.size());
        for (int i = 0; i < priceInputs.size(); i++) {
            OrderPricingService.LineInput input = priceInputs.get(i);
            OrderPricingService.LineCalculation calc = calculation.lines().get(i);
            ProductVariant variantRef = variantRepository.getReferenceById(input.snapshot().variantId());

            OrderItem item = new OrderItem();
            item.setVariant(variantRef);
            item.setProductNameSnapshot(input.snapshot().productName());
            item.setVariantNameSnapshot(input.snapshot().variantName());
            item.setSkuSnapshot(input.snapshot().sku());
            item.setQuantity(input.quantity().setScale(3, RoundingMode.HALF_UP));
            item.setUnitPrice(calc.unitPrice());
            item.setDiscountAmount(calc.discountAmount());
            item.setTaxAmount(calc.taxAmount());
            item.setLineTotal(calc.lineTotal());
            orderItems.add(item);
        }

        List<OrderAddress> addresses = List.of(
                toOrderAddressSnapshot(shippingSource, OrderAddressType.SHIPPING),
                toOrderAddressSnapshot(billingSource, OrderAddressType.BILLING)
        );

        OrderStatusHistory initialHistory = new OrderStatusHistory();
        initialHistory.setPreviousStatus(null);
        initialHistory.setNewStatus(OrderStatus.PENDING_CONFIRMATION);
        initialHistory.setChangedBy(customer);
        initialHistory.setChangeReason("Order created and pending payment confirmation");

        OrderCreationPersistenceService.PersistedOrderBundle persisted = creationPersistenceService.persistOrderGraph(
                order, orderItems, addresses, initialHistory, checkoutSource.sourceCartId()
        );

        // 7. Initiate payment outside DB write transaction (order stays PENDING_CONFIRMATION)
        boolean paymentInitiated = false;
        String paymentNumber = null;
        OrderPaymentIntegrationPort paymentPort = paymentPortProvider.getIfAvailable();
        if (paymentPort != null && persisted.order().getGrandTotal().compareTo(BigDecimal.ZERO) > 0) {
            String payKey = request.idempotencyKey() != null && !request.idempotencyKey().isBlank()
                    ? request.idempotencyKey().trim()
                    : persisted.order().getOrderNumber();
            OrderPaymentIntegrationPort.PaymentInitiationResult payResult = paymentPort.initiatePayment(
                    persisted.order().getOrderId(),
                    persisted.order().getOrderNumber(),
                    authenticatedUserId,
                    persisted.order().getGrandTotal(),
                    persisted.order().getCurrencyCode(),
                    payKey
            );
            if (payResult != null && payResult.initiated()) {
                paymentInitiated = true;
                paymentNumber = payResult.paymentNumber();
            }
        }

        return orderMapper.toOrderResponse(
                persisted.order(),
                persisted.items(),
                persisted.addresses(),
                persisted.history(),
                paymentInitiated,
                paymentNumber
        );
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getCustomerOrder(Long authenticatedUserId, Long orderId) {
        OrderEntity order = orderRepository.findWithUserByOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));
        if (!order.getUser().getUserId().equals(authenticatedUserId)) {
            throw new OrderOwnershipException("You do not have permission to access this order");
        }
        return loadFullOrderResponse(order, false, null);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getCustomerOrderByReference(Long authenticatedUserId, String orderNumber) {
        OrderEntity order = orderRepository.findByOrderNumberIgnoreCase(orderNumber.trim())
                .orElseThrow(() -> new OrderNotFoundException("Order not found with reference: " + orderNumber));
        if (!order.getUser().getUserId().equals(authenticatedUserId)) {
            throw new OrderOwnershipException("You do not have permission to access this order");
        }
        return loadFullOrderResponse(order, false, null);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderPagedResponse<OrderSummaryResponse> getCustomerOrders(
            Long authenticatedUserId,
            OrderStatus status,
            Pageable pageable
    ) {
        Pageable bounded = clampPageable(pageable);
        Page<OrderEntity> page = status != null
                ? orderRepository.findByUser_UserIdAndOrderStatusOrderByCreatedAtDesc(authenticatedUserId, status, bounded)
                : orderRepository.findByUser_UserIdOrderByCreatedAtDesc(authenticatedUserId, bounded);
        return OrderPagedResponse.from(page.map(orderMapper::toSummaryResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getAdminOrder(Long orderId) {
        OrderEntity order = orderRepository.findWithUserByOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));
        return loadFullOrderResponse(order, false, null);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderPagedResponse<OrderSummaryResponse> searchOrdersForAdmin(OrderSearchRequest filter, Pageable pageable) {
        Pageable bounded = clampPageable(pageable);
        Page<OrderEntity> page = orderRepository.findAll(OrderSpecifications.withSearchCriteria(filter), bounded);
        return OrderPagedResponse.from(page.map(orderMapper::toSummaryResponse));
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatusAsAdmin(Long adminUserId, Long orderId, UpdateOrderStatusRequest request) {
        OrderEntity order = orderRepository.findWithLockByOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));
        User actor = userRepository.findById(adminUserId)
                .orElseThrow(() -> new UserNotFoundException("Admin user not found"));

        OrderStatus previous = order.getOrderStatus();
        OrderStatus target = request.status();
        lifecycleValidator.validateTransition(previous, target);

        LocalDateTime now = LocalDateTime.now();
        order.setOrderStatus(target);
        if (target == OrderStatus.CONFIRMED && order.getConfirmedAt() == null) {
            order.setConfirmedAt(now);
        } else if (target == OrderStatus.DELIVERED && order.getDeliveredAt() == null) {
            order.setDeliveredAt(now);
        } else if (target == OrderStatus.CANCELLED && order.getCancelledAt() == null) {
            order.setCancelledAt(now);
        }
        OrderEntity saved = orderRepository.save(order);

        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrder(saved);
        history.setPreviousStatus(previous);
        history.setNewStatus(target);
        history.setChangedBy(actor);
        history.setChangeReason(trimToNull(request.reason()));
        statusHistoryRepository.save(history);

        return loadFullOrderResponse(saved, false, null);
    }

    private ResolvedCheckoutSource resolveCheckoutItems(Long userId, CreateOrderRequest request) {
        OrderCartIntegrationPort cartPort = cartPortProvider.getIfAvailable();
        if (cartPort != null && (request.items() == null || request.items().isEmpty())) {
            OrderCartIntegrationPort.CartSnapshot cart = cartPort.getActiveCartForUser(userId)
                    .orElseThrow(() -> new OrderCreationException("No active shopping cart found for customer"));
            if (!userId.equals(cart.userId())) {
                throw new OrderOwnershipException("Cart does not belong to authenticated customer");
            }
            if (cart.items() == null || cart.items().isEmpty()) {
                throw new OrderCreationException("Cannot place order from an empty cart");
            }
            List<OrderLineRequest> merged = mergeLines(
                    cart.items().stream().map(ci -> new OrderLineRequest(ci.variantId(), ci.quantity())).toList()
            );
            return new ResolvedCheckoutSource(cart.cartId(), cart.couponCode(), merged);
        }

        if (request.items() == null || request.items().isEmpty()) {
            throw new OrderCreationException("Order must contain at least one item");
        }
        return new ResolvedCheckoutSource(null, null, mergeLines(request.items()));
    }

    private List<OrderLineRequest> mergeLines(List<OrderLineRequest> rawLines) {
        Map<Long, BigDecimal> consolidated = new LinkedHashMap<>();
        for (OrderLineRequest line : rawLines) {
            if (line.quantity() == null || line.quantity().compareTo(BigDecimal.ZERO) <= 0) {
                throw new OrderPricingException("Order item quantity must be greater than zero");
            }
            consolidated.merge(line.variantId(), line.quantity(), BigDecimal::add);
        }
        return consolidated.entrySet().stream()
                .map(e -> new OrderLineRequest(e.getKey(), e.getValue()))
                .toList();
    }

    private OrderAddress toOrderAddressSnapshot(CustomerAddress src, OrderAddressType type) {
        OrderAddress snapshot = new OrderAddress();
        snapshot.setAddressType(type);
        snapshot.setRecipientName(src.getRecipientName());
        snapshot.setRecipientPhone(src.getMobileNumber());
        snapshot.setAddressLine1(src.getAddressLine1());
        snapshot.setAddressLine2(src.getAddressLine2());
        snapshot.setLandmark(src.getLandmark());
        snapshot.setCity(src.getCity());
        snapshot.setDistrict(src.getDistrict());
        snapshot.setState(src.getState());
        snapshot.setPostalCode(src.getPostalCode());
        snapshot.setCountry(src.getCountry());
        try {
            Map<String, Object> jsonMap = new LinkedHashMap<>();
            jsonMap.put("sourceAddressId", src.getAddressId());
            jsonMap.put("addressType", src.getAddressType() != null ? src.getAddressType().name() : null);
            jsonMap.put("recipientName", src.getRecipientName());
            jsonMap.put("recipientPhone", src.getMobileNumber());
            jsonMap.put("addressLine1", src.getAddressLine1());
            jsonMap.put("city", src.getCity());
            jsonMap.put("state", src.getState());
            jsonMap.put("postalCode", src.getPostalCode());
            jsonMap.put("country", src.getCountry());
            snapshot.setAddressSnapshot(objectMapper.writeValueAsString(jsonMap));
        } catch (Exception ex) {
            snapshot.setAddressSnapshot(null);
        }
        return snapshot;
    }

    private OrderResponse loadFullOrderResponse(OrderEntity order, boolean paymentInitiated, String paymentNumber) {
        List<OrderItem> items = orderItemRepository.findByOrderIdWithVariant(order.getOrderId());
        List<OrderAddress> addresses = orderAddressRepository.findByOrder_OrderIdOrderByOrderAddressIdAsc(order.getOrderId());
        List<OrderStatusHistory> history = statusHistoryRepository.findByOrder_OrderIdOrderByHistoryIdAsc(order.getOrderId());
        return orderMapper.toOrderResponse(order, items, addresses, history, paymentInitiated, paymentNumber);
    }

    private long toCatalogPricingUnits(BigDecimal qty) {
        return Math.max(1L, qty.setScale(0, RoundingMode.CEILING).longValue());
    }

    private Pageable clampPageable(Pageable pageable) {
        if (pageable == null || pageable.isUnpaged()) {
            return PageRequest.of(0, 20);
        }
        int boundedSize = Math.min(pageable.getPageSize(), OrderConstants.MAX_PAGE_SIZE);
        return PageRequest.of(pageable.getPageNumber(), boundedSize, pageable.getSort());
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private record ResolvedCheckoutSource(Long sourceCartId, String couponCode, List<OrderLineRequest> lines) {
    }
}
