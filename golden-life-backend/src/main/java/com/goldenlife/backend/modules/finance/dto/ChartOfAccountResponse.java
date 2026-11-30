package com.goldenlife.backend.modules.finance.dto;

import com.goldenlife.backend.modules.finance.enums.AccountStatus;
import com.goldenlife.backend.modules.finance.enums.AccountType;
import com.goldenlife.backend.modules.finance.enums.NormalBalance;

public record ChartOfAccountResponse(
        Long accountId,
        String accountCode,
        String accountName,
        AccountType accountType,
        NormalBalance normalBalance,
        AccountStatus accountStatus
) {}
