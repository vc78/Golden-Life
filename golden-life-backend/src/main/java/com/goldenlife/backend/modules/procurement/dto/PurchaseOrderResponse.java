package com.goldenlife.backend.modules.procurement.dto;

import com.goldenlife.backend.modules.procurement.enums.PurchaseOrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PurchaseOrderResponse(
        Long purchaseOrderId,
        String poNumber,
        Long supplierId,
        LocalDate orderDate,
        LocalDate expectedDeliveryDate,
        PurchaseOrderStatus status,
        BigDecimal subtotal,
        BigDecimal taxAmount,
        BigDecimal totalAmount
) {}
