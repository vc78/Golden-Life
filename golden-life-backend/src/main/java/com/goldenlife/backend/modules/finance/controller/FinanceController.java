package com.goldenlife.backend.modules.finance.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.finance.dto.ChartOfAccountResponse;
import com.goldenlife.backend.modules.finance.dto.FinancialTransactionResponse;
import com.goldenlife.backend.modules.finance.dto.PostFinancialTransactionRequest;
import com.goldenlife.backend.modules.finance.service.FinanceService;
import com.goldenlife.backend.modules.user.service.AuthenticatedUserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/finance")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_ADMIN','AUDITOR') or hasAuthority('FINANCE_VIEW')")
public class FinanceController {

    private final FinanceService financeService;
    private final AuthenticatedUserService authenticatedUserService;

    public FinanceController(
            FinanceService financeService,
            AuthenticatedUserService authenticatedUserService
    ) {
        this.financeService = financeService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @GetMapping("/accounts")
    public ResponseEntity<ApiResponse<Page<ChartOfAccountResponse>>> listAccounts(
            @PageableDefault(size = 50) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.success("Chart of accounts retrieved", financeService.listAccounts(pageable)));
    }

    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<Page<FinancialTransactionResponse>>> listTransactions(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.success("Financial transactions retrieved", financeService.listTransactions(pageable)));
    }

    @GetMapping("/transactions/{transactionId:\\d+}")
    public ResponseEntity<ApiResponse<FinancialTransactionResponse>> getTransaction(
            @PathVariable Long transactionId
    ) {
        return ResponseEntity.ok(ApiResponse.success("Financial transaction retrieved", financeService.getTransaction(transactionId)));
    }

    @PostMapping("/transactions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_ADMIN') or hasAuthority('FINANCE_MANAGE')")
    public ResponseEntity<ApiResponse<FinancialTransactionResponse>> postTransaction(
            @Valid @RequestBody PostFinancialTransactionRequest request,
            Authentication authentication
    ) {
        Long actorId = authenticatedUserService.requireActiveAuthenticatedUser(authentication).getUserId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Financial transaction posted", financeService.postTransaction(request, actorId)));
    }
}
