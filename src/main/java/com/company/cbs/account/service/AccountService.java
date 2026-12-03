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
import com.company.cbs.security.entity.AppRole;
import com.company.cbs.security.entity.AppUser;
import com.company.cbs.security.repository.AppUserRepository;
import com.company.cbs.transaction.entity.Transaction;
import com.company.cbs.transaction.entity.TransactionStatus;
import com.company.cbs.transaction.entity.TransactionType;
import com.company.cbs.transaction.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class AccountService {

    private final AccountRespository accountRespository;
    private final CustomerRepository customerRepository;
    private final AppUserRepository appUserRepository;
    private final TransactionRepository transactionRepository;
    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    public AccountService(AccountRespository accountRespository,
                          CustomerRepository customerRepository,
                          AppUserRepository appUserRepository,
                          TransactionRepository transactionRepository){
        this.accountRespository = accountRespository;
        this.customerRepository = customerRepository;
        this.appUserRepository = appUserRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public AccountResponse createAccount(AccountCreateRequest request){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        AppUser appUser = appUserRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        if(appUser.getAppRole()==AppRole.CUSTOMER && !appUser.getCustomer().getId().equals(request.customerId())){
            throw new AccessDeniedException(
                    "You cannot create an account for another customer"
            );
        }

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

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        AppUser appUser = appUserRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));


        Account account = accountRespository.findByAccountNumber(accountNumber)
                .orElseThrow(()->
                        new ResourceNotFoundException("Account not found:" + accountNumber)
                );

        if(appUser.getAppRole() == AppRole.ADMIN){
            return mapToResponse(account);
        }

        if(appUser.getCustomer() == null){
            throw new AccessDeniedException(
                    "No customer profile is associated with this user"
            );
        }

        Long loggedInCustomerId = appUser.getCustomer().getId();

        Long accountOwnerId = account.getCustomer().getId();

        if(!loggedInCustomerId.equals(accountOwnerId)){
            throw new AccessDeniedException(
                    "You are not authorized to access this account"
            );
        }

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

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        AppUser appUser = appUserRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        log.info("Transfer initiated");

        if(request.getFromAccountNumber().equals(request.getToAccountNumber())){
            throw new IllegalArgumentException("Source and Destination accounts must be different");
        }

        Account fromAccount = accountRespository
                .findByAccountNumberWithCustomer(request.getFromAccountNumber())
                .orElseThrow(()->
                        new ResourceNotFoundException("Source Account Not found"));

        if(appUser.getAppRole() != AppRole.ADMIN){
            if (appUser.getCustomer() == null) {
                throw new AccessDeniedException(
                        "No customer profile associated with this user"
                );
            }

            if (fromAccount.getCustomer() == null) {
                throw new AccessDeniedException(
                        "Source account has no customer owner"
                );
            }

            Long loggedInCustomerId =
                    appUser.getCustomer().getId();

            Long sourceAccountOwnerId =
                    fromAccount.getCustomer().getId();

            if (!loggedInCustomerId.equals(sourceAccountOwnerId)) {
                throw new AccessDeniedException(
                        "You are not authorized to transfer funds from this account"
                );
            }
        }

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

        // Saving the Transaction
        String transactionReference = "TXN-"+UUID.randomUUID();
        Transaction transaction = new Transaction();
        transaction.setTransactionReference(transactionReference);
        transaction.setSourceAccount(fromAccount);
        transaction.setDestinationAccount(toAccount);
        transaction.setAmount(request.getAmount());
        transaction.setTransactionType(TransactionType.FUND_TRANSFER);
        transaction.setStatus(TransactionStatus.SUCCESS);
        transaction.setDescription("Fund Transfer");
        transactionRepository.save(transaction);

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
