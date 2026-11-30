package com.goldenlife.backend.modules.order.repository;

import com.goldenlife.backend.modules.order.entity.OrderInvoice;
import com.goldenlife.backend.modules.order.enums.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderInvoiceRepository extends JpaRepository<OrderInvoice, Long> {

    List<OrderInvoice> findByOrder_OrderIdOrderByInvoiceIdDesc(Long orderId);

    Optional<OrderInvoice> findFirstByOrder_OrderIdAndInvoiceStatusNotOrderByInvoiceIdDesc(Long orderId, InvoiceStatus excludedStatus);

    boolean existsByOrder_OrderIdAndInvoiceStatusNot(Long orderId, InvoiceStatus excludedStatus);

    Optional<OrderInvoice> findByInvoiceNumberIgnoreCase(String invoiceNumber);
}
