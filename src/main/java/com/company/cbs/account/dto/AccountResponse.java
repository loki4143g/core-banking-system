package com.company.cbs.account.dto;

import com.company.cbs.account.entity.AccountStatus;
import com.company.cbs.account.entity.AccountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponse(

        String accountNumber,
        String accountHolderName,
        AccountType accountType,
        BigDecimal balance,
        AccountStatus accountStatus,
        LocalDateTime createdAt

) {
}
