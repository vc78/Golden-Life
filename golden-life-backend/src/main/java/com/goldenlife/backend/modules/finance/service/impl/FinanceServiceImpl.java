package com.goldenlife.backend.modules.finance.service.impl;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;
import com.goldenlife.backend.integration.contract.finance.FinancePostingContract;
import com.goldenlife.backend.modules.finance.dto.ChartOfAccountResponse;
import com.goldenlife.backend.modules.finance.dto.FinancialTransactionResponse;
import com.goldenlife.backend.modules.finance.dto.PostFinancialTransactionRequest;
import com.goldenlife.backend.modules.finance.entity.FinancialTransaction;
import com.goldenlife.backend.modules.finance.enums.FinancialTransactionStatus;
import com.goldenlife.backend.modules.finance.enums.FinancialTransactionType;
import com.goldenlife.backend.modules.finance.enums.TransactionDirection;
import com.goldenlife.backend.modules.finance.repository.ChartOfAccountRepository;
import com.goldenlife.backend.modules.finance.repository.FinancialTransactionRepository;
import com.goldenlife.backend.modules.finance.service.FinanceService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class FinanceServiceImpl implements FinanceService, FinancePostingContract {

    private final ChartOfAccountRepository accountRepository;
    private final FinancialTransactionRepository transactionRepository;

    public FinanceServiceImpl(
            ChartOfAccountRepository accountRepository,
            FinancialTransactionRepository transactionRepository
    ) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ChartOfAccountResponse> listAccounts(Pageable pageable) {
        return accountRepository.findAll(pageable).map(a -> new ChartOfAccountResponse(
                a.getAccountId(),
                a.getAccountCode(),
                a.getAccountName(),
                a.getAccountType(),
                a.getNormalBalance(),
                a.getAccountStatus()
        ));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FinancialTransactionResponse> listTransactions(Pageable pageable) {
        return transactionRepository.findAll(pageable).map(this::toResponse);
    }

    @Override
    @Transactional
    public FinancialTransactionResponse postTransaction(PostFinancialTransactionRequest request, Long actorUserId) {
        String ref = request.transactionReference().trim();
        Optional<FinancialTransaction> existing = transactionRepository.findByTransactionReference(ref);
        if (existing.isPresent()) {
            return toResponse(existing.get());
        }

        FinancialTransaction tx = new FinancialTransaction();
        tx.setTransactionReference(ref);
        tx.setTransactionType(request.transactionType());
        tx.setTransactionDirection(request.transactionDirection());
        tx.setReferenceType(request.referenceType());
        tx.setReferenceId(request.referenceId());
        tx.setTransactionAmount(request.transactionAmount().setScale(2, RoundingMode.HALF_UP));
        tx.setCurrencyCode(request.currencyCode() != null && !request.currencyCode().isBlank()
                ? request.currencyCode().trim().toUpperCase()
                : "INR");
        tx.setPaymentMethod(request.paymentMethod());
        tx.setTransactionDate(LocalDateTime.now());
        tx.setTransactionStatus(FinancialTransactionStatus.SUCCESS);
        tx.setExternalTransactionReference(request.externalTransactionReference());
        tx.setRecordedBy(actorUserId);
        tx.setTransactionDescription(request.transactionDescription());

        return toResponse(transactionRepository.save(tx));
    }

    @Override
    @Transactional(readOnly = true)
    public FinancialTransactionResponse getTransaction(Long transactionId) {
        FinancialTransaction tx = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Financial transaction not found: " + transactionId));
        return toResponse(tx);
    }

    @Override
    @Transactional
    public PostingResult post(PostingRequest request) {
        String ref = request.idempotencyKey().trim();
        if (ref.length() > 100) {
            ref = ref.substring(0, 100);
        }
        Optional<FinancialTransaction> existing = transactionRepository.findByTransactionReference(ref);
        if (existing.isPresent()) {
            return new PostingResult(true, existing.get().getFinancialTransactionId(), true);
        }

        FinancialTransactionType txType = switch (request.sourceModule().toLowerCase()) {
            case "payment" -> FinancialTransactionType.CUSTOMER_PAYMENT;
            case "membership" -> FinancialTransactionType.MEMBERSHIP_PAYMENT;
            case "procurement" -> FinancialTransactionType.SUPPLIER_PAYMENT;
            case "refund" -> FinancialTransactionType.CUSTOMER_REFUND;
            default -> FinancialTransactionType.OTHER;
        };
        TransactionDirection direction = (txType == FinancialTransactionType.SUPPLIER_PAYMENT
                || txType == FinancialTransactionType.CUSTOMER_REFUND)
                ? TransactionDirection.OUTGOING
                : TransactionDirection.INCOMING;
        BigDecimal amount = request.debitAmount().max(request.creditAmount()).setScale(2, RoundingMode.HALF_UP);

        FinancialTransaction tx = new FinancialTransaction();
        tx.setTransactionReference(ref);
        tx.setTransactionType(txType);
        tx.setTransactionDirection(direction);
        tx.setReferenceType(request.sourceModule().toUpperCase());
        tx.setTransactionAmount(amount);
        tx.setCurrencyCode(request.currency() != null && !request.currency().isBlank()
                ? request.currency().trim().toUpperCase()
                : "INR");
        tx.setTransactionDate(LocalDateTime.now());
        tx.setTransactionStatus(FinancialTransactionStatus.SUCCESS);
        tx.setExternalTransactionReference(request.sourceReference());
        tx.setTransactionDescription(request.description());

        FinancialTransaction saved = transactionRepository.save(tx);
        return new PostingResult(true, saved.getFinancialTransactionId(), false);
    }

    private FinancialTransactionResponse toResponse(FinancialTransaction tx) {
        return new FinancialTransactionResponse(
                tx.getFinancialTransactionId(),
                tx.getTransactionReference(),
                tx.getTransactionType(),
                tx.getTransactionDirection(),
                tx.getReferenceType(),
                tx.getReferenceId(),
                tx.getTransactionAmount(),
                tx.getCurrencyCode(),
                tx.getTransactionStatus(),
                tx.getTransactionDate(),
                tx.getTransactionDescription()
        );
    }
}
