package com.chase.payments.repository;

import com.chase.payments.entity.BankTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Bank Transaction Repository
 */
@Repository
public interface BankTransactionRepository extends JpaRepository<BankTransaction, Long> {
    Optional<BankTransaction> findByReferenceId(String referenceId);
    List<BankTransaction> findByReferenceIdAndStatus(String referenceId, BankTransaction.TransactionStatus status);
    List<BankTransaction> findByStatus(BankTransaction.TransactionStatus status);
}

