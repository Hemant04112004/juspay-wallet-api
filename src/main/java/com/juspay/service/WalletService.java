package com.juspay.service;

import com.juspay.dto.TopupRequest;
import com.juspay.dto.TransactionResponse;
import com.juspay.dto.TransferRequest;
import com.juspay.dto.WithdrawRequest;
import com.juspay.entity.Transaction;
import com.juspay.entity.User;
import com.juspay.exception.InsufficientBalanceException;
import com.juspay.exception.InvalidTransactionException;
import com.juspay.exception.ResourceNotFoundException;
import com.juspay.repository.TransactionRepository;
import com.juspay.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class WalletService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public WalletService(UserRepository userRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    private void ensureUserVerified(User user) {
        if (!Boolean.TRUE.equals(user.getEmailVerified())) {
            throw new InvalidTransactionException("Complete email OTP verification before wallet operations");
        }
    }

    private User resolveRecipient(String identifier) {
        String value = identifier == null ? "" : identifier.trim();
        if (value.isEmpty()) {
            throw new InvalidTransactionException("Recipient identifier is required");
        }

        Optional<User> recipient = value.contains("@")
                ? userRepository.findByEmail(value)
                : userRepository.findByPhoneNumber(value);

        return recipient.orElseThrow(() ->
                new ResourceNotFoundException("Recipient not found. Use registered email or phone."));
    }

    @Transactional
    public TransactionResponse topup(Long userId, TopupRequest request) {
        // Check for idempotency
        if (request.getIdempotencyKey() != null) {
            var existingTxn = transactionRepository.findByIdempotencyKey(request.getIdempotencyKey());
            if (existingTxn.isPresent()) {
                log.info("Idempotent topup request: {}", request.getIdempotencyKey());
                return TransactionResponse.fromEntity(existingTxn.get());
            }
        }

        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("Amount must be greater than 0");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        ensureUserVerified(user);

        Transaction transaction = Transaction.builder()
                .user(user)
                .type(Transaction.TransactionType.TOPUP)
                .amount(request.getAmount())
                .status(Transaction.TransactionStatus.PENDING)
            .description(request.getRazorpayOrderId() != null && !request.getRazorpayOrderId().isBlank()
                ? "Razorpay Order: " + request.getRazorpayOrderId().trim()
                : "Wallet topup")
                .idempotencyKey(request.getIdempotencyKey())
                .build();

        try {
            // Update user balance
            user.setWalletBalance(user.getWalletBalance().add(request.getAmount()));
            userRepository.save(user);

            // Mark transaction as success
            transaction.setStatus(Transaction.TransactionStatus.SUCCESS);
            transaction.setCompletedAt(LocalDateTime.now());
            transaction.setBalanceAfter(user.getWalletBalance());

            transactionRepository.save(transaction);
            log.info("Topup successful: userId={}, amount={}", userId, request.getAmount());

            return TransactionResponse.fromEntity(transaction);
        } catch (Exception e) {
            transaction.setStatus(Transaction.TransactionStatus.FAILED);
            transaction.setFailureReason(e.getMessage());
            transactionRepository.save(transaction);
            throw new InvalidTransactionException("Topup failed: " + e.getMessage());
        }
    }

    @Transactional
    public TransactionResponse withdraw(Long userId, WithdrawRequest request) {
        // Check for idempotency
        if (request.getIdempotencyKey() != null) {
            var existingTxn = transactionRepository.findByIdempotencyKey(request.getIdempotencyKey());
            if (existingTxn.isPresent()) {
                log.info("Idempotent withdrawal request: {}", request.getIdempotencyKey());
                return TransactionResponse.fromEntity(existingTxn.get());
            }
        }

        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("Amount must be greater than 0");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        ensureUserVerified(user);

        if (user.getWalletBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance. Available: " + user.getWalletBalance());
        }

        Transaction transaction = Transaction.builder()
                .user(user)
                .type(Transaction.TransactionType.WITHDRAWAL)
                .amount(request.getAmount())
                .status(Transaction.TransactionStatus.PENDING)
                .idempotencyKey(request.getIdempotencyKey())
                .build();

        try {
            // Update user balance
            user.setWalletBalance(user.getWalletBalance().subtract(request.getAmount()));
            userRepository.save(user);

            // Mark transaction as success
            transaction.setStatus(Transaction.TransactionStatus.SUCCESS);
            transaction.setCompletedAt(LocalDateTime.now());
            transaction.setBalanceAfter(user.getWalletBalance());

            transactionRepository.save(transaction);
            log.info("Withdrawal successful: userId={}, amount={}", userId, request.getAmount());

            return TransactionResponse.fromEntity(transaction);
        } catch (Exception e) {
            transaction.setStatus(Transaction.TransactionStatus.FAILED);
            transaction.setFailureReason(e.getMessage());
            transactionRepository.save(transaction);
            throw new InvalidTransactionException("Withdrawal failed: " + e.getMessage());
        }
    }

    @Transactional
    public TransactionResponse transfer(Long senderId, TransferRequest request) {
        // Check for idempotency
        if (request.getIdempotencyKey() != null) {
            var existingTxn = transactionRepository.findByIdempotencyKey(request.getIdempotencyKey());
            if (existingTxn.isPresent()) {
                log.info("Idempotent transfer request: {}", request.getIdempotencyKey());
                return TransactionResponse.fromEntity(existingTxn.get());
            }
        }

        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("Amount must be greater than 0");
        }

        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("Sender not found"));
        ensureUserVerified(sender);

        User recipient = resolveRecipient(request.getRecipientIdentifier());

        if (sender.getId().equals(recipient.getId())) {
            throw new InvalidTransactionException("Cannot transfer to yourself");
        }

        if (sender.getWalletBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance. Available: " + sender.getWalletBalance());
        }

        Transaction senderTransaction = Transaction.builder()
                .user(sender)
                .recipient(recipient)
                .type(Transaction.TransactionType.TRANSFER)
                .amount(request.getAmount())
                .description(request.getDescription())
                .status(Transaction.TransactionStatus.PENDING)
                .idempotencyKey(request.getIdempotencyKey())
                .build();

        try {
            // Update sender balance
            sender.setWalletBalance(sender.getWalletBalance().subtract(request.getAmount()));
            userRepository.save(sender);

            // Update recipient balance
            recipient.setWalletBalance(recipient.getWalletBalance().add(request.getAmount()));
            userRepository.save(recipient);

            // Create sender transaction record
            senderTransaction.setStatus(Transaction.TransactionStatus.SUCCESS);
            senderTransaction.setCompletedAt(LocalDateTime.now());
            senderTransaction.setBalanceAfter(sender.getWalletBalance());
            transactionRepository.save(senderTransaction);

            // Create recipient transaction record
            Transaction recipientTransaction = Transaction.builder()
                    .user(recipient)
                    .recipient(sender)
                    .type(Transaction.TransactionType.RECEIVED)
                    .amount(request.getAmount())
                    .description(request.getDescription())
                    .status(Transaction.TransactionStatus.SUCCESS)
                    .completedAt(LocalDateTime.now())
                    .balanceAfter(recipient.getWalletBalance())
                    .build();
            transactionRepository.save(recipientTransaction);

            log.info("Transfer successful: senderId={}, recipientId={}, amount={}", 
                    senderId, recipient.getId(), request.getAmount());

            return TransactionResponse.fromEntity(senderTransaction);
        } catch (Exception e) {
            senderTransaction.setStatus(Transaction.TransactionStatus.FAILED);
            senderTransaction.setFailureReason(e.getMessage());
            transactionRepository.save(senderTransaction);
            throw new InvalidTransactionException("Transfer failed: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactionHistory(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Page<Transaction> transactions = transactionRepository.findByUserOrderByCreatedAtDesc(user, pageable);
        List<TransactionResponse> responses = transactions.stream()
                .map(TransactionResponse::fromEntity)
                .collect(Collectors.toList());

        return new PageImpl<>(responses, pageable, transactions.getTotalElements());
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactionsByType(Long userId, 
            Transaction.TransactionType type, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Page<Transaction> transactions = transactionRepository
                .findByUserAndTypeOrderByCreatedAtDesc(user, type, pageable);
        List<TransactionResponse> responses = transactions.stream()
                .map(TransactionResponse::fromEntity)
                .collect(Collectors.toList());

        return new PageImpl<>(responses, pageable, transactions.getTotalElements());
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactionsByDateRange(Long userId, 
            LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Page<Transaction> transactions = transactionRepository
                .findByUserAndCreatedAtBetweenOrderByCreatedAtDesc(user, startDate, endDate, pageable);
        List<TransactionResponse> responses = transactions.stream()
                .map(TransactionResponse::fromEntity)
                .collect(Collectors.toList());

        return new PageImpl<>(responses, pageable, transactions.getTotalElements());
    }
}
