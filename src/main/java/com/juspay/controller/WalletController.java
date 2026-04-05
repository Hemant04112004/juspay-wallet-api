package com.juspay.controller;

import com.juspay.dto.TopupRequest;
import com.juspay.dto.TransactionResponse;
import com.juspay.dto.TransferRequest;
import com.juspay.dto.WithdrawRequest;
import com.juspay.entity.Transaction;
import com.juspay.service.UserService;
import com.juspay.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/wallet")
@Tag(name = "Wallet", description = "Wallet and transaction management endpoints")
@SecurityRequirement(name = "bearerAuth")
@Slf4j
public class WalletController {

    private final UserService userService;
    private final WalletService walletService;

    public WalletController(UserService userService, WalletService walletService) {
        this.userService = userService;
        this.walletService = walletService;
    }

    private Long getUserIdFromAuth(Authentication authentication) {
        return (Long) authentication.getDetails();
    }

    @GetMapping("/balance")
    @Operation(summary = "Get wallet balance")
    public ResponseEntity<BigDecimal> getBalance(Authentication authentication) {
        Long userId = getUserIdFromAuth(authentication);
        log.info("Balance check for userId: {}", userId);
        BigDecimal balance = userService.getBalance(userId);
        return ResponseEntity.ok(balance);
    }

    @PostMapping("/topup")
    @Operation(summary = "Add money to wallet (topup)")
    public ResponseEntity<TransactionResponse> topup(
            Authentication authentication,
            @Valid @RequestBody TopupRequest request) {
        Long userId = getUserIdFromAuth(authentication);
        log.info("Topup request for userId: {}, amount: {}", userId, request.getAmount());
        TransactionResponse response = walletService.topup(userId, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/withdraw")
    @Operation(summary = "Withdraw money from wallet")
    public ResponseEntity<TransactionResponse> withdraw(
            Authentication authentication,
            @Valid @RequestBody WithdrawRequest request) {
        Long userId = getUserIdFromAuth(authentication);
        log.info("Withdrawal request for userId: {}, amount: {}", userId, request.getAmount());
        TransactionResponse response = walletService.withdraw(userId, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/transfer")
    @Operation(summary = "Transfer money to another user")
    public ResponseEntity<TransactionResponse> transfer(
            Authentication authentication,
            @Valid @RequestBody TransferRequest request) {
        Long senderId = getUserIdFromAuth(authentication);
        log.info("Transfer request from userId: {}, recipient: {}, amount: {}", 
            senderId, request.getRecipientIdentifier(), request.getAmount());
        TransactionResponse response = walletService.transfer(senderId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/transactions")
    @Operation(summary = "Get transaction history with pagination")
    public ResponseEntity<Page<TransactionResponse>> getTransactionHistory(
            Authentication authentication,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Long userId = getUserIdFromAuth(authentication);
        log.info("Fetching transaction history for userId: {}", userId);
        Page<TransactionResponse> transactions = walletService.getTransactionHistory(userId, pageable);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/transactions/type/{type}")
    @Operation(summary = "Filter transactions by type")
    public ResponseEntity<Page<TransactionResponse>> getTransactionsByType(
            Authentication authentication,
            @PathVariable String type,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Long userId = getUserIdFromAuth(authentication);
        Transaction.TransactionType txnType = Transaction.TransactionType.valueOf(type.toUpperCase());
        log.info("Fetching transactions by type {} for userId: {}", type, userId);
        Page<TransactionResponse> transactions = walletService.getTransactionsByType(userId, txnType, pageable);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/transactions/date-range")
    @Operation(summary = "Filter transactions by date range")
    public ResponseEntity<Page<TransactionResponse>> getTransactionsByDateRange(
            Authentication authentication,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Long userId = getUserIdFromAuth(authentication);
        log.info("Fetching transactions between {} and {} for userId: {}", startDate, endDate, userId);
        Page<TransactionResponse> transactions = walletService.getTransactionsByDateRange(userId, startDate, endDate, pageable);
        return ResponseEntity.ok(transactions);
    }
}
