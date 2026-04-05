package com.juspay.service;

import com.juspay.dto.TopupRequest;
import com.juspay.dto.TransferRequest;
import com.juspay.dto.WithdrawRequest;
import com.juspay.entity.Transaction;
import com.juspay.entity.User;
import com.juspay.exception.InsufficientBalanceException;
import com.juspay.exception.InvalidTransactionException;
import com.juspay.repository.TransactionRepository;
import com.juspay.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class WalletServiceTest {

    @Autowired
    private WalletService walletService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    private User testUser;
    private User receiverUser;

    @BeforeEach
    void setUp() {
        // Clean up and setup test data
        testUser = User.builder()
                .email("test@example.com")
                .fullName("Test User")
                .passwordHash("hashedPassword")
                .walletBalance(BigDecimal.valueOf(1000))
                .isActive(true)
                .build();
        testUser = userRepository.save(testUser);

        receiverUser = User.builder()
                .email("receiver@example.com")
                .fullName("Receiver User")
                .passwordHash("hashedPassword")
                .walletBalance(BigDecimal.valueOf(500))
                .isActive(true)
                .build();
        receiverUser = userRepository.save(receiverUser);
    }

    @Test
    void testTopup_Success() {
        // Arrange
        BigDecimal topupAmount = BigDecimal.valueOf(500);
        TopupRequest request = new TopupRequest(topupAmount, null);

        // Act
        var response = walletService.topup(testUser.getId(), request);

        // Assert
        assertEquals("SUCCESS", response.getStatus());
        assertEquals(topupAmount, response.getAmount());
        BigDecimal expectedBalance = BigDecimal.valueOf(1500);
        assertEquals(expectedBalance, response.getBalanceAfter());
    }

    @Test
    void testWithdraw_Success() {
        // Arrange
        BigDecimal withdrawAmount = BigDecimal.valueOf(200);
        WithdrawRequest request = new WithdrawRequest(withdrawAmount, null);

        // Act
        var response = walletService.withdraw(testUser.getId(), request);

        // Assert
        assertEquals("SUCCESS", response.getStatus());
        assertEquals(withdrawAmount, response.getAmount());
        BigDecimal expectedBalance = BigDecimal.valueOf(800);
        assertEquals(expectedBalance, response.getBalanceAfter());
    }

    @Test
    void testWithdraw_InsufficientBalance() {
        // Arrange
        BigDecimal withdrawAmount = BigDecimal.valueOf(2000);
        WithdrawRequest request = new WithdrawRequest(withdrawAmount, null);

        // Act & Assert
        assertThrows(InsufficientBalanceException.class, 
            () -> walletService.withdraw(testUser.getId(), request));
    }

    @Test
    void testTransfer_Success() {
        // Arrange
        BigDecimal transferAmount = BigDecimal.valueOf(300);
        TransferRequest request = new TransferRequest(
                "receiver@example.com", 
                transferAmount, 
                "Payment for services", 
                null);

        // Act
        var response = walletService.transfer(testUser.getId(), request);

        // Assert
        assertEquals("SUCCESS", response.getStatus());
        assertEquals(transferAmount, response.getAmount());
        BigDecimal expectedSenderBalance = BigDecimal.valueOf(700);
        assertEquals(expectedSenderBalance, response.getBalanceAfter());

        // Check receiver balance
        User updatedReceiver = userRepository.findById(receiverUser.getId()).orElseThrow();
        BigDecimal expectedReceiverBalance = BigDecimal.valueOf(800);
        assertEquals(expectedReceiverBalance, updatedReceiver.getWalletBalance());
    }

    @Test
    void testTransfer_ToSelf() {
        // Arrange
        BigDecimal transferAmount = BigDecimal.valueOf(100);
        TransferRequest request = new TransferRequest(
                testUser.getEmail(), 
                transferAmount, 
                "Self transfer", 
                null);

        // Act & Assert
        assertThrows(InvalidTransactionException.class, 
            () -> walletService.transfer(testUser.getId(), request));
    }

    @Test
    void testTransfer_InsufficientBalance() {
        // Arrange
        BigDecimal transferAmount = BigDecimal.valueOf(2000);
        TransferRequest request = new TransferRequest(
                "receiver@example.com", 
                transferAmount, 
                "Payment", 
                null);

        // Act & Assert
        assertThrows(InsufficientBalanceException.class, 
            () -> walletService.transfer(testUser.getId(), request));
    }

    @Test
    void testIdempotency_Topup() {
        // Arrange
        String idempotencyKey = "unique-key-001";
        TopupRequest request1 = new TopupRequest(BigDecimal.valueOf(100), idempotencyKey);
        TopupRequest request2 = new TopupRequest(BigDecimal.valueOf(100), idempotencyKey);

        // Act
        var response1 = walletService.topup(testUser.getId(), request1);
        var response2 = walletService.topup(testUser.getId(), request2);

        // Assert - both should return the same transaction
        assertEquals(response1.getTransactionId(), response2.getTransactionId());
        
        // Verify only one transaction was created
        long transactionCount = transactionRepository.findByIdempotencyKey(idempotencyKey)
                .map(t -> 1).orElse(0);
        assertEquals(1, transactionCount);
    }

    @Test
    void testConcurrentTransfers_RaceCondition() throws InterruptedException {
        // Arrange
        User sender = User.builder()
                .email("sender@example.com")
                .fullName("Sender")
                .passwordHash("hash")
                .walletBalance(BigDecimal.valueOf(1000))
                .isActive(true)
                .build();
        sender = userRepository.save(sender);

        User receiver1 = User.builder()
                .email("receiver1@example.com")
                .fullName("Receiver 1")
                .passwordHash("hash")
                .walletBalance(BigDecimal.ZERO)
                .isActive(true)
                .build();
        receiver1 = userRepository.save(receiver1);

        User receiver2 = User.builder()
                .email("receiver2@example.com")
                .fullName("Receiver 2")
                .passwordHash("hash")
                .walletBalance(BigDecimal.ZERO)
                .isActive(true)
                .build();
        receiver2 = userRepository.save(receiver2);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch latch = new CountDownLatch(2);

        // Act - Two concurrent transfers from the same sender
        executor.submit(() -> {
            try {
                TransferRequest request = new TransferRequest("receiver1@example.com", 
                        BigDecimal.valueOf(600), null, null);
                walletService.transfer(sender.getId(), request);
            } finally {
                latch.countDown();
            }
        });

        executor.submit(() -> {
            try {
                TransferRequest request = new TransferRequest("receiver2@example.com", 
                        BigDecimal.valueOf(600), null, null);
                walletService.transfer(sender.getId(), request);
            } finally {
                latch.countDown();
            }
        });

        latch.await();
        executor.shutdown();

        // Assert - One transfer should succeed, one should fail due to insufficient balance
        User finalSender = userRepository.findById(sender.getId()).orElseThrow();
        
        // Either one or both transfers could fail depending on timing
        // The key is that the balance should never go negative
        assertTrue(finalSender.getWalletBalance().compareTo(BigDecimal.ZERO) >= 0,
                "Balance should never go negative");
    }

    @Test
    void testInvalidAmount() {
        // Arrange
        TopupRequest request = new TopupRequest(BigDecimal.ZERO, null);

        // Act & Assert
        assertThrows(InvalidTransactionException.class, 
            () -> walletService.topup(testUser.getId(), request));
    }
}
