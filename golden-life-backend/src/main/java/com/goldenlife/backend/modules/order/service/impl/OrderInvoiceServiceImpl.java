package com.goldenlife.backend.modules.order.service.impl;

import com.goldenlife.backend.modules.order.dto.request.GenerateInvoiceRequest;
import com.goldenlife.backend.modules.order.dto.response.InvoiceResponse;
import com.goldenlife.backend.modules.order.entity.OrderEntity;
import com.goldenlife.backend.modules.order.entity.OrderInvoice;
import com.goldenlife.backend.modules.order.enums.InvoiceStatus;
import com.goldenlife.backend.modules.order.enums.InvoiceType;
import com.goldenlife.backend.modules.order.enums.OrderStatus;
import com.goldenlife.backend.modules.order.exception.InvoiceGenerationException;
import com.goldenlife.backend.modules.order.exception.OrderNotFoundException;
import com.goldenlife.backend.modules.order.exception.OrderOwnershipException;
import com.goldenlife.backend.modules.order.integration.OrderInvoiceDocumentPort;
import com.goldenlife.backend.modules.order.mapper.OrderMapper;
import com.goldenlife.backend.modules.order.repository.OrderEntityRepository;
import com.goldenlife.backend.modules.order.repository.OrderInvoiceRepository;
import com.goldenlife.backend.modules.order.service.OrderInvoiceService;
import com.goldenlife.backend.modules.order.validation.OrderReferenceGenerator;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
public class OrderInvoiceServiceImpl implements OrderInvoiceService {

    private final OrderEntityRepository orderRepository;
    private final OrderInvoiceRepository invoiceRepository;
    private final OrderMapper orderMapper;
    private final ObjectProvider<OrderInvoiceDocumentPort> documentPortProvider;

    public OrderInvoiceServiceImpl(
            OrderEntityRepository orderRepository,
            OrderInvoiceRepository invoiceRepository,
            OrderMapper orderMapper,
            ObjectProvider<OrderInvoiceDocumentPort> documentPortProvider
    ) {
        this.orderRepository = orderRepository;
        this.invoiceRepository = invoiceRepository;
        this.orderMapper = orderMapper;
        this.documentPortProvider = documentPortProvider;
    }

    @Override
    @Transactional
    public InvoiceResponse generateInvoiceForOrder(Long orderId, GenerateInvoiceRequest request) {
        OrderEntity order = orderRepository.findWithLockByOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));
        if (order.getOrderStatus() == OrderStatus.CANCELLED || order.getOrderStatus() == OrderStatus.DRAFT) {
            throw new InvoiceGenerationException("Cannot generate invoice for order in status: " + order.getOrderStatus());
        }
        if (invoiceRepository.existsByOrder_OrderIdAndInvoiceStatusNot(orderId, InvoiceStatus.CANCELLED)) {
            throw new InvoiceGenerationException("An active invoice already exists for order: " + orderId);
        }

        BigDecimal taxableAmount = order.getItemsSubtotal()
                .subtract(order.getDiscountTotal())
                .add(order.getShippingFee())
                .add(order.getHandlingFee())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalTax = order.getTaxTotal().setScale(2, RoundingMode.HALF_UP);
        BigDecimal invoiceTotal = taxableAmount.add(totalTax).setScale(2, RoundingMode.HALF_UP);

        OrderInvoice invoice = new OrderInvoice();
        invoice.setInvoiceNumber(OrderReferenceGenerator.generateReference("GL-INV"));
        invoice.setOrder(order);
        invoice.setInvoiceType(request != null && request.invoiceType() != null ? request.invoiceType() : InvoiceType.TAX_INVOICE);
        invoice.setInvoiceStatus(InvoiceStatus.ISSUED);
        invoice.setSellerGstin(request != null ? trimToNull(request.sellerGstin()) : null);
        invoice.setBuyerGstin(request != null ? trimToNull(request.buyerGstin()) : null);
        invoice.setTaxableAmount(taxableAmount);

        if (request != null && request.interState()) {
            invoice.setIgstAmount(totalTax);
            invoice.setCgstAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
            invoice.setSgstAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        } else {
            BigDecimal halfTax = totalTax.divide(new BigDecimal("2"), 2, RoundingMode.HALF_UP);
            invoice.setCgstAmount(halfTax);
            invoice.setSgstAmount(totalTax.subtract(halfTax).setScale(2, RoundingMode.HALF_UP));
            invoice.setIgstAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        }
        invoice.setCessAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        invoice.setTotalTax(totalTax);
        invoice.setInvoiceTotal(invoiceTotal);
        invoice.setIssuedAt(LocalDateTime.now());

        OrderInvoiceDocumentPort documentPort = documentPortProvider.getIfAvailable();
        if (documentPort != null) {
            documentPort.renderInvoiceDocument(invoice).ifPresent(invoice::setInvoiceDocumentUrl);
        }

        return orderMapper.toInvoiceResponse(invoiceRepository.save(invoice));
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceResponse getCustomerInvoice(Long authenticatedUserId, Long orderId) {
        OrderEntity order = orderRepository.findWithUserByOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));
        if (!order.getUser().getUserId().equals(authenticatedUserId)) {
            throw new OrderOwnershipException("You do not have permission to view this order's invoice");
        }
        OrderInvoice invoice = invoiceRepository
                .findFirstByOrder_OrderIdAndInvoiceStatusNotOrderByInvoiceIdDesc(orderId, InvoiceStatus.CANCELLED)
                .orElseThrow(() -> new InvoiceGenerationException("No issued invoice found for order: " + orderId));
        return orderMapper.toInvoiceResponse(invoice);
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceResponse getAdminInvoice(Long orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new OrderNotFoundException("Order not found with id: " + orderId);
        }
        OrderInvoice invoice = invoiceRepository
                .findFirstByOrder_OrderIdAndInvoiceStatusNotOrderByInvoiceIdDesc(orderId, InvoiceStatus.CANCELLED)
                .orElseThrow(() -> new InvoiceGenerationException("No issued invoice found for order: " + orderId));
        return orderMapper.toInvoiceResponse(invoice);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
