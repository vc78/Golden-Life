package com.goldenlife.backend.modules.order.dto.response;

import com.goldenlife.backend.modules.order.enums.InvoiceStatus;
import com.goldenlife.backend.modules.order.enums.InvoiceType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InvoiceResponse(
        Long invoiceId,
        String invoiceNumber,
        Long orderId,
        InvoiceType invoiceType,
        InvoiceStatus invoiceStatus,
        String sellerGstin,
        String buyerGstin,
        BigDecimal taxableAmount,
        BigDecimal cgstAmount,
        BigDecimal sgstAmount,
        BigDecimal igstAmount,
        BigDecimal cessAmount,
        BigDecimal totalTax,
        BigDecimal invoiceTotal,
        String invoiceDocumentUrl,
        LocalDateTime issuedAt,
        LocalDateTime cancelledAt
) {
}
