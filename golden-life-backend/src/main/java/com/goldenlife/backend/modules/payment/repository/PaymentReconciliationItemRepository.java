package com.goldenlife.backend.modules.payment.repository;

import com.goldenlife.backend.modules.payment.entity.PaymentReconciliationItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentReconciliationItemRepository extends JpaRepository<PaymentReconciliationItem, Long> {

    List<PaymentReconciliationItem> findByReconciliation_ReconciliationIdOrderByReconciliationItemIdAsc(Long reconciliationId);
}
