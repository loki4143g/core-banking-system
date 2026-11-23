package com.company.cbs.account.dto;

import com.company.cbs.account.entity.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AccountCreateRequest(

        @NotBlank(message = "Account Holder Name is required")
        @Size(max = 100, message = "Name cannot exceed 100 characters")
        String accountHolderName,

        @NotNull(message = "Account Type is required")
        AccountType accountType,

        @NotNull(message = "Customer Id is required")
        Long customerId
) {
}
