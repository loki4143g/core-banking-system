package com.company.cbs.transaction.dto;

import com.company.cbs.transaction.entity.TransactionStatus;
import com.company.cbs.transaction.entity.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        String transactionReference,
        String sourceAccountNumber,
        String destinationAccountNumber,
        BigDecimal amount,
        TransactionType transactionType,
        TransactionStatus status,
        String description,
        LocalDateTime createdAt
) {
}
