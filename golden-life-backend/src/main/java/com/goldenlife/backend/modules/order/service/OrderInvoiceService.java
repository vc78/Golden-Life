package com.goldenlife.backend.modules.order.service;

import com.goldenlife.backend.modules.order.dto.request.GenerateInvoiceRequest;
import com.goldenlife.backend.modules.order.dto.response.InvoiceResponse;

public interface OrderInvoiceService {

    InvoiceResponse generateInvoiceForOrder(Long orderId, GenerateInvoiceRequest request);

    InvoiceResponse getCustomerInvoice(Long authenticatedUserId, Long orderId);

    InvoiceResponse getAdminInvoice(Long orderId);
}
