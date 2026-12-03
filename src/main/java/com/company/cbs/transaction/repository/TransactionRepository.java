package com.company.cbs.transaction.repository;

import com.company.cbs.transaction.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByTransactionReference(String transactionReference);

    Page<Transaction> findBySourceAccount_IdOrDestinationAccountId(
            Long sourceAccountId,
            Long destinationAccountId,
            Pageable pageable
    );

    Page<Transaction> findBySourceAccount_Customer_IdOrDestinationAccount_Customer_Id(
            Long sourceCustomerId,
            Long destinationCustomerId,
            Pageable pageable
    );

    Page<Transaction> findBySourceAccount_AccountNumberOrDestinationAccount_AccountNumber(
            String sourceAccountNumber,
            String destinationAccountNumber,
            Pageable pageable
    );

    Page<Transaction> findAll(Pageable pageable);
}
