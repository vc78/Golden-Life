package com.goldenlife.backend.modules.finance.repository;

import com.goldenlife.backend.modules.finance.entity.FinancialTransaction;
import com.goldenlife.backend.modules.finance.enums.FinancialTransactionStatus;
import com.goldenlife.backend.modules.finance.enums.FinancialTransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FinancialTransactionRepository extends JpaRepository<FinancialTransaction, Long> {
    Optional<FinancialTransaction> findByTransactionReference(String transactionReference);
    Page<FinancialTransaction> findByTransactionType(FinancialTransactionType type, Pageable pageable);
    Page<FinancialTransaction> findByTransactionStatus(FinancialTransactionStatus status, Pageable pageable);
}
