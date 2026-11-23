package com.company.cbs.account.controller;

import com.company.cbs.account.dto.AccountCreateRequest;
import com.company.cbs.account.dto.AccountNameUpdateRequest;
import com.company.cbs.account.dto.AccountResponse;
import com.company.cbs.account.dto.TransferRequest;
import com.company.cbs.account.repository.AccountRespository;
import com.company.cbs.account.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService accountService;
    private final AccountRespository accountRespository;

    public AccountController(AccountService accountService, AccountRespository accountRespository){
        this.accountService = accountService;
        this.accountRespository = accountRespository;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @Valid @RequestBody AccountCreateRequest request
            ){
        AccountResponse response = accountService.createAccount(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PatchMapping("/{accountNumber}/holder-name")
    public ResponseEntity<AccountResponse> updateAccountHolderName(
            @PathVariable String accountNumber,
            @Valid @RequestBody AccountNameUpdateRequest request
            ){
        AccountResponse response = accountService.updateAccountHolderName(
                accountNumber,
                request.accountHolderName()
        );

        return ResponseEntity.ok(response);
    }


    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> getAccount(
            @PathVariable String accountNumber
    ){
        AccountResponse response = accountService.getAccount(accountNumber);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/transfer")
    public ResponseEntity<String> transferMoney(
            @Valid @RequestBody TransferRequest request
            ){
        accountService.transferMoney(request);

        return ResponseEntity.ok("Transfer Successful");
    }
}
