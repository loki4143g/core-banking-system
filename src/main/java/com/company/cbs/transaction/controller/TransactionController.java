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
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionHistoryService transactionHistoryService;

    public TransactionController(TransactionHistoryService transactionHistoryService) {
        this.transactionHistoryService = transactionHistoryService;
    }

    @GetMapping
    public ResponseEntity<Page<TransactionResponse>> getTransactions(

            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable
    ){

        Page<TransactionResponse> transactions = transactionHistoryService.fetchTransactionHistory(pageable);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/{transactionReference}")
    public ResponseEntity<TransactionResponse> getTransactionByReference(
            @PathVariable String transactionReference) {

        TransactionResponse response =
                transactionHistoryService.fetchTransactionByReference(
                        transactionReference);

        return ResponseEntity.ok(response);
    }

}
