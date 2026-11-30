package com.goldenlife.backend.modules.order.dto.request;

import com.goldenlife.backend.modules.order.enums.InvoiceType;
import jakarta.validation.constraints.Size;

public record GenerateInvoiceRequest(
        InvoiceType invoiceType,

        @Size(max = 15, message = "Seller GSTIN cannot exceed 15 characters")
        String sellerGstin,

        @Size(max = 15, message = "Buyer GSTIN cannot exceed 15 characters")
        String buyerGstin,

        boolean interState
) {
}
