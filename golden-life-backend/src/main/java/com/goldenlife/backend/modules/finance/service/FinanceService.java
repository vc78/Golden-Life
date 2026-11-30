package com.goldenlife.backend.modules.finance.service;

import com.goldenlife.backend.modules.finance.dto.ChartOfAccountResponse;
import com.goldenlife.backend.modules.finance.dto.FinancialTransactionResponse;
import com.goldenlife.backend.modules.finance.dto.PostFinancialTransactionRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FinanceService {

    Page<ChartOfAccountResponse> listAccounts(Pageable pageable);

    Page<FinancialTransactionResponse> listTransactions(Pageable pageable);

    FinancialTransactionResponse postTransaction(PostFinancialTransactionRequest request, Long actorUserId);

    FinancialTransactionResponse getTransaction(Long transactionId);
}
