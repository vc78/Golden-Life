package com.goldenlife.backend.modules.order.integration;

import com.goldenlife.backend.modules.order.entity.OrderInvoice;

import java.util.Optional;

/**
 * Integration contract with external document/PDF storage for rendered GST invoices.
 */
public interface OrderInvoiceDocumentPort {

    Optional<String> renderInvoiceDocument(OrderInvoice invoice);
}
