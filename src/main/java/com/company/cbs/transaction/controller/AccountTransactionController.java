package com.company.cbs.transaction.controller;

import com.company.cbs.transaction.dto.TransactionResponse;
import com.company.cbs.transaction.service.TransactionHistoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountTransactionController {

    private final TransactionHistoryService transactionHistoryService;

    public AccountTransactionController(TransactionHistoryService transactionHistoryService) {
        this.transactionHistoryService = transactionHistoryService;
    }

    @GetMapping("/{accountNumber}/transactions")
    public ResponseEntity<Page<TransactionResponse>> getAccountTransactionHistory(
            @PathVariable String accountNumber,
            @PageableDefault(
                    size = 5,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable
    ){
        Page<TransactionResponse> transactions =
                transactionHistoryService.fetchAccountTransactionHistory(
                        accountNumber,
                        pageable
                );

        return ResponseEntity.ok(transactions);
    }
}
