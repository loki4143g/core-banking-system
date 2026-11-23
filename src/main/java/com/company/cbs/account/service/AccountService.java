package com.company.cbs.account.service;

import com.company.cbs.account.dto.AccountCreateRequest;
import com.company.cbs.account.dto.AccountResponse;
import com.company.cbs.account.dto.TransferRequest;
import com.company.cbs.account.entity.Account;
import com.company.cbs.account.entity.AccountStatus;
import com.company.cbs.account.repository.AccountRespository;
import com.company.cbs.customer.entity.Customer;
import com.company.cbs.customer.repository.CustomerRepository;
import com.company.cbs.exception.InsufficientBalanceException;
import com.company.cbs.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class AccountService {

    private final AccountRespository accountRespository;
    private final CustomerRepository customerRepository;
    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    public AccountService(AccountRespository accountRespository,
                          CustomerRepository customerRepository){
        this.accountRespository = accountRespository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public AccountResponse createAccount(AccountCreateRequest request){

        Customer customer = customerRepository
                .findById(request.customerId())
                .orElseThrow(()->
                        new ResourceNotFoundException("Customer Not Found")
                );

        String accountNumber;

        do{
            accountNumber = "CBS" +
                    UUID.randomUUID().toString()
                            .replace("-","")
                            .substring(0,12)
                            .toUpperCase();
        } while(accountRespository.existsByAccountNumber(accountNumber));

        log.info("Creating new account: {}", accountNumber);

        Account account = new Account(accountNumber,
                request.accountHolderName(),
                request.accountType(),
                customer);
        Account savedAccount = accountRespository.save(account);

        log.info("Account {} created successfully", accountNumber);

        return mapToResponse(savedAccount);
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(String accountNumber){
        Account account = accountRespository.findByAccountNumber(accountNumber)
                .orElseThrow(()->
                        new ResourceNotFoundException("Account not found:" + accountNumber)
                );

        return mapToResponse(account);
    }

    @Transactional
    public AccountResponse updateAccountHolderName(String accountNumber,
                                                   String newName){
        Account account = accountRespository
                .findByAccountNumber(accountNumber)
                .orElseThrow(()->
                        new ResourceNotFoundException("Account not found:" + accountNumber)
                );
        account.updateAccountHolderName(newName);

        return  mapToResponse(account);
    }

    // Transfer Money Method
    @Transactional
    public void transferMoney(TransferRequest request){

        log.info("Transfer initiated");

        if(request.getFromAccountNumber().equals(request.getToAccountNumber())){
            throw new IllegalArgumentException("Source and Destination accounts must be different");
        }

        Account fromAccount = accountRespository
                .findByAccountNumber(request.getFromAccountNumber())
                .orElseThrow(()->
                        new ResourceNotFoundException("Source Account Not found"));

        Account toAccount = accountRespository
                .findByAccountNumber(request.getToAccountNumber())
                .orElseThrow(()->
                        new ResourceNotFoundException("Destination Account Not found"));

        if(fromAccount.getAccountStatus() != AccountStatus.ACTIVE ||
            toAccount.getAccountStatus() != AccountStatus.ACTIVE){
            throw new IllegalArgumentException("Both Accounts must be active");
        }

        if(request.getAmount().compareTo(BigDecimal.ZERO)<=0){
            throw new IllegalArgumentException("Transfer amount must be positive");
        }

        if(fromAccount.getBalance().compareTo(request.getAmount())<0){
            throw new InsufficientBalanceException("Insufficient Balance");
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(request.getAmount()));
        //throw new RuntimeException("Simulated transfer failure");
        toAccount.setBalance(toAccount.getBalance().add(request.getAmount()));
        log.info("Transfer Successful from account {} to account {}",fromAccount.getAccountNumber(), toAccount.getAccountNumber());
    }

    private AccountResponse mapToResponse(Account account){
        return new AccountResponse(
                account.getAccountNumber(),
                account.getAccountHolderName(),
                account.getAccountType(),
                account.getBalance(),
                account.getAccountStatus(),
                account.getCreatedAt()
        );
    }
}
