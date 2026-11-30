package com.goldenlife.backend.modules.order.mapper;

import com.goldenlife.backend.modules.order.dto.response.InvoiceResponse;
import com.goldenlife.backend.modules.order.dto.response.OrderAddressResponse;
import com.goldenlife.backend.modules.order.dto.response.OrderCancellationResponse;
import com.goldenlife.backend.modules.order.dto.response.OrderItemResponse;
import com.goldenlife.backend.modules.order.dto.response.OrderResponse;
import com.goldenlife.backend.modules.order.dto.response.OrderStatusHistoryResponse;
import com.goldenlife.backend.modules.order.dto.response.OrderSummaryResponse;
import com.goldenlife.backend.modules.order.dto.response.RefundResponse;
import com.goldenlife.backend.modules.order.dto.response.ReturnItemResponse;
import com.goldenlife.backend.modules.order.dto.response.ReturnResponse;
import com.goldenlife.backend.modules.order.dto.response.ShipmentResponse;
import com.goldenlife.backend.modules.order.entity.OrderAddress;
import com.goldenlife.backend.modules.order.entity.OrderCancellation;
import com.goldenlife.backend.modules.order.entity.OrderEntity;
import com.goldenlife.backend.modules.order.entity.OrderInvoice;
import com.goldenlife.backend.modules.order.entity.OrderItem;
import com.goldenlife.backend.modules.order.entity.OrderRefund;
import com.goldenlife.backend.modules.order.entity.OrderReturn;
import com.goldenlife.backend.modules.order.entity.OrderReturnItem;
import com.goldenlife.backend.modules.order.entity.OrderShipment;
import com.goldenlife.backend.modules.order.entity.OrderStatusHistory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderMapper {

    public OrderSummaryResponse toSummaryResponse(OrderEntity order) {
        return new OrderSummaryResponse(
                order.getOrderId(),
                order.getOrderNumber(),
                order.getUser().getUserId(),
                order.getOrderType(),
                order.getOrderStatus(),
                order.getCurrencyCode(),
                order.getItemsSubtotal(),
                order.getDiscountTotal(),
                order.getTaxTotal(),
                order.getShippingFee(),
                order.getHandlingFee(),
                order.getGrandTotal(),
                order.getPlacedAt(),
                order.getConfirmedAt(),
                order.getDeliveredAt(),
                order.getCancelledAt()
        );
    }

    public OrderResponse toOrderResponse(
            OrderEntity order,
            List<OrderItem> items,
            List<OrderAddress> addresses,
            List<OrderStatusHistory> history,
            boolean paymentInitiated,
            String paymentNumber
    ) {
        return new OrderResponse(
                order.getOrderId(),
                order.getOrderNumber(),
                order.getUser().getUserId(),
                order.getOrderType(),
                order.getOrderStatus(),
                order.getCurrencyCode(),
                order.getItemsSubtotal(),
                order.getDiscountTotal(),
                order.getTaxTotal(),
                order.getShippingFee(),
                order.getHandlingFee(),
                order.getGrandTotal(),
                order.getCustomerNotes(),
                order.getPlacedAt(),
                order.getConfirmedAt(),
                order.getDeliveredAt(),
                order.getCancelledAt(),
                order.getCreatedAt(),
                items.stream().map(this::toItemResponse).toList(),
                addresses.stream().map(this::toAddressResponse).toList(),
                history.stream().map(this::toHistoryResponse).toList(),
                paymentInitiated,
                paymentNumber
        );
    }

    public OrderItemResponse toItemResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getOrderItemId(),
                item.getVariant().getVariantId(),
                item.getProductNameSnapshot(),
                item.getVariantNameSnapshot(),
                item.getSkuSnapshot(),
                item.getQuantity(),
                item.getFulfilledQuantity(),
                item.getCancelledQuantity(),
                item.getUnitPrice(),
                item.getDiscountAmount(),
                item.getTaxAmount(),
                item.getLineTotal()
        );
    }

    public OrderAddressResponse toAddressResponse(OrderAddress address) {
        return new OrderAddressResponse(
                address.getOrderAddressId(),
                address.getAddressType(),
                address.getRecipientName(),
                address.getRecipientPhone(),
                address.getAddressLine1(),
                address.getAddressLine2(),
                address.getLandmark(),
                address.getCity(),
                address.getDistrict(),
                address.getState(),
                address.getPostalCode(),
                address.getCountry()
        );
    }

    public OrderStatusHistoryResponse toHistoryResponse(OrderStatusHistory history) {
        return new OrderStatusHistoryResponse(
                history.getHistoryId(),
                history.getPreviousStatus(),
                history.getNewStatus(),
                history.getChangedBy() != null ? history.getChangedBy().getUserId() : null,
                history.getChangeReason(),
                history.getChangedAt()
        );
    }

    public OrderCancellationResponse toCancellationResponse(OrderCancellation cancellation) {
        return new OrderCancellationResponse(
                cancellation.getCancellationId(),
                cancellation.getCancellationReference(),
                cancellation.getOrder().getOrderId(),
                cancellation.getOrder().getOrderNumber(),
                cancellation.getCancellationCategory(),
                cancellation.getCancellationStatus(),
                cancellation.getCancellationReason(),
                cancellation.isRefundRequired(),
                cancellation.getRequestedAt(),
                cancellation.getReviewedAt(),
                cancellation.getProcessedAt(),
                cancellation.getAdminNotes()
        );
    }

    public ReturnItemResponse toReturnItemResponse(OrderReturnItem item) {
        return new ReturnItemResponse(
                item.getReturnItemId(),
                item.getOrderItem().getOrderItemId(),
                item.getVariant().getVariantId(),
                item.getRequestedQuantity(),
                item.getApprovedQuantity(),
                item.getReceivedQuantity(),
                item.getAcceptedQuantity(),
                item.getRejectedQuantity(),
                item.getUnitRefundAmount(),
                item.getItemCondition(),
                item.getInspectionNotes()
        );
    }

    public ReturnResponse toReturnResponse(OrderReturn orderReturn, List<OrderReturnItem> items) {
        return new ReturnResponse(
                orderReturn.getReturnId(),
                orderReturn.getReturnReference(),
                orderReturn.getOrder().getOrderId(),
                orderReturn.getOrder().getOrderNumber(),
                orderReturn.getReturnCategory(),
                orderReturn.getReturnStatus(),
                orderReturn.getReturnMethod(),
                orderReturn.getReturnReason(),
                orderReturn.getCustomerNotes(),
                orderReturn.getAdminNotes(),
                orderReturn.getRequestedAt(),
                orderReturn.getReviewedAt(),
                orderReturn.getCompletedAt(),
                items.stream().map(this::toReturnItemResponse).toList()
        );
    }

    public RefundResponse toRefundResponse(OrderRefund refund) {
        return new RefundResponse(
                refund.getRefundId(),
                refund.getRefundReference(),
                refund.getOrder().getOrderId(),
                refund.getOrderReturn() != null ? refund.getOrderReturn().getReturnId() : null,
                refund.getOrderCancellation() != null ? refund.getOrderCancellation().getCancellationId() : null,
                refund.getRefundAmount(),
                refund.getRefundReason(),
                refund.getRefundStatus(),
                refund.getRefundMethod(),
                refund.getGatewayRefundId(),
                refund.getInitiatedAt(),
                refund.getProcessedAt(),
                refund.getFailureReason()
        );
    }

    public InvoiceResponse toInvoiceResponse(OrderInvoice invoice) {
        return new InvoiceResponse(
                invoice.getInvoiceId(),
                invoice.getInvoiceNumber(),
                invoice.getOrder().getOrderId(),
                invoice.getInvoiceType(),
                invoice.getInvoiceStatus(),
                invoice.getSellerGstin(),
                invoice.getBuyerGstin(),
                invoice.getTaxableAmount(),
                invoice.getCgstAmount(),
                invoice.getSgstAmount(),
                invoice.getIgstAmount(),
                invoice.getCessAmount(),
                invoice.getTotalTax(),
                invoice.getInvoiceTotal(),
                invoice.getInvoiceDocumentUrl(),
                invoice.getIssuedAt(),
                invoice.getCancelledAt()
        );
    }

    public ShipmentResponse toShipmentResponse(OrderShipment shipment) {
        return new ShipmentResponse(
                shipment.getShipmentId(),
                shipment.getShipmentReference(),
                shipment.getOrder().getOrderId(),
                shipment.getWarehouseId(),
                shipment.getShipmentStatus(),
                shipment.getDeliveryPartner(),
                shipment.getTrackingNumber(),
                shipment.getTrackingUrl(),
                shipment.getDeliveredTo(),
                shipment.getDeliveryProofUrl(),
                shipment.getFailureReason(),
                shipment.getExpectedDeliveryAt(),
                shipment.getDispatchedAt(),
                shipment.getDeliveredAt()
        );
    }
}
