package com.goldenlife.backend.modules.payment.repository;

import com.goldenlife.backend.modules.payment.entity.PaymentReconciliation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentReconciliationRepository extends JpaRepository<PaymentReconciliation, Long> {

    Page<PaymentReconciliation> findAllByOrderByReconciliationIdDesc(Pageable pageable);
}
