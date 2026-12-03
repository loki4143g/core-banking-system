package com.company.cbs.transaction.service;

import com.company.cbs.account.entity.Account;
import com.company.cbs.account.repository.AccountRespository;
import com.company.cbs.exception.ResourceNotFoundException;
import com.company.cbs.security.entity.AppRole;
import com.company.cbs.security.entity.AppUser;
import com.company.cbs.security.repository.AppUserRepository;
import com.company.cbs.transaction.dto.TransactionResponse;
import com.company.cbs.transaction.entity.Transaction;
import com.company.cbs.transaction.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class TransactionHistoryService {

    private final AppUserRepository appUserRepository;
    private final TransactionRepository transactionRepository;
    private final AccountRespository accountRespository;

    public TransactionHistoryService(AppUserRepository appUserRepository, TransactionRepository transactionRepository,
                                     AccountRespository accountRespository) {
        this.appUserRepository = appUserRepository;
        this.transactionRepository = transactionRepository;
        this.accountRespository = accountRespository;
    }

    @Transactional(readOnly = true)
    public TransactionResponse fetchTransactionByReference(String referenceNumber){
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        AppUser appUser = appUserRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User does not exist"));

        Transaction transaction = transactionRepository.findByTransactionReference(referenceNumber)
                .orElseThrow(()->
                        new ResourceNotFoundException(
                                "Transaction Not Found: "+referenceNumber
                        ));
        if(appUser.getAppRole()==AppRole.ADMIN){
            return mapToResponse(transaction);
        }

        if(appUser.getAppRole()==AppRole.CUSTOMER){
            if(appUser.getCustomer()==null){
                throw new AccessDeniedException(
                        "Customer profile is not linked to this user"
                );
            }
            Long customerId = appUser.getCustomer().getId();
            Long sourceCustomerId = transaction.getSourceAccount().getCustomer().getId();
            Long destinationCustomerId = transaction.getDestinationAccount().getCustomer().getId();
            boolean isOwner = customerId.equals(sourceCustomerId) || customerId.equals(destinationCustomerId);
            if(!isOwner){
                throw new AccessDeniedException("You are not authorized to view this transaction");
            }
            return mapToResponse(transaction);
        }

        throw new AccessDeniedException("access denied");
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> fetchAccountTransactionHistory(String accountNumber,
                                                                    Pageable pageable){
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        AppUser appUser = appUserRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User does not exist"));

        Account account = accountRespository.findByAccountNumber(accountNumber)
                .orElseThrow(()->
                        new ResourceNotFoundException(
                                "Account not found: "+accountNumber));
        if(appUser.getAppRole()==AppRole.ADMIN){
            Page<Transaction> transactions = transactionRepository.findBySourceAccount_AccountNumberOrDestinationAccount_AccountNumber(
                    accountNumber,
                    accountNumber,
                    pageable
            );
            return transactions.map(this::mapToResponse);
        }
        if (appUser.getAppRole() == AppRole.CUSTOMER) {

            if (appUser.getCustomer() == null) {
                throw new AccessDeniedException(
                        "Customer profile is not linked to this user");
            }

            if (account.getCustomer() == null ||
                    !appUser.getCustomer().getId()
                            .equals(account.getCustomer().getId())) {

                throw new AccessDeniedException(
                        "You are not authorized to view this account's transactions");
            }

            Page<Transaction> transactions =
                    transactionRepository
                            .findBySourceAccount_AccountNumberOrDestinationAccount_AccountNumber(
                                    accountNumber,
                                    accountNumber,
                                    pageable
                            );

            return transactions.map(this::mapToResponse);
        }

        throw new AccessDeniedException("Access denied");
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> fetchTransactionHistory(
            Pageable pageable) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        AppUser appUser = appUserRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User does not exist"));

        Page<Transaction> transactions;

        if (appUser.getAppRole() == AppRole.ADMIN) {

            transactions = transactionRepository.findAll(pageable);

        } else if (appUser.getAppRole() == AppRole.CUSTOMER) {

            if (appUser.getCustomer() == null) {
                throw new AccessDeniedException(
                        "Customer profile is not linked to this user");
            }

            Long customerId = appUser.getCustomer().getId();

            transactions = transactionRepository
                    .findBySourceAccount_Customer_IdOrDestinationAccount_Customer_Id(
                            customerId,
                            customerId,
                            pageable
                    );

        } else {
            throw new AccessDeniedException("Access denied");
        }

        return transactions.map(this::mapToResponse);
    }

    private TransactionResponse mapToResponse(Transaction transaction) {

        return new TransactionResponse(
                transaction.getId(),
                transaction.getTransactionReference(),
                transaction.getSourceAccount().getAccountNumber(),
                transaction.getDestinationAccount().getAccountNumber(),
                transaction.getAmount(),
                transaction.getTransactionType(),
                transaction.getStatus(),
                transaction.getDescription(),
                transaction.getCreatedAt()
        );
    }
}
