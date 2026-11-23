package com.company.cbs.account.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AccountNameUpdateRequest(
        @NotBlank(message = "Account Holder name is required")
        @Size(max=100, message = "Account Holder name cannot exceed 100 characters")
        String accountHolderName
) {
}
