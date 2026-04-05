package com.juspay.repository;

import com.juspay.entity.Transaction;
import com.juspay.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Page<Transaction> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);

    Page<Transaction> findByUserAndTypeOrderByCreatedAtDesc(User user, 
            Transaction.TransactionType type, Pageable pageable);

    Page<Transaction> findByUserAndCreatedAtBetweenOrderByCreatedAtDesc(User user, 
            LocalDateTime start, LocalDateTime end, Pageable pageable);

    Optional<Transaction> findByIdempotencyKey(String idempotencyKey);

    Optional<Transaction> findByTransactionId(String transactionId);
}
