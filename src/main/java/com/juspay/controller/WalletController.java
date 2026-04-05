package com.juspay.controller;

import com.juspay.dto.*;
import com.juspay.entity.Transaction;
import com.juspay.service.RazorpayService;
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
    private final RazorpayService razorpayService;

    public WalletController(UserService userService, WalletService walletService, RazorpayService razorpayService) {
        this.userService = userService;
        this.walletService = walletService;
        this.razorpayService = razorpayService;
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

    @PostMapping("/payment/create-order")
    @Operation(summary = "Create Razorpay payment order for wallet topup")
    public ResponseEntity<RazorpayOrderResponse> createPaymentOrder(
            Authentication authentication,
            @Valid @RequestBody RazorpayOrderRequest request) {
        Long userId = getUserIdFromAuth(authentication);
        log.info("Creating Razorpay order for userId: {}, amount: {}", userId, request.getAmount());
        
        String orderId = razorpayService.createOrder(request.getAmount(), request.getDescription());
        
        // Get current user details
        com.juspay.entity.User user = userService.getUserById(userId);
        
        RazorpayOrderResponse response = RazorpayOrderResponse.builder()
                .orderId(orderId)
            .key(razorpayService.getKeyId())
                .amount(request.getAmount())
                .currency("INR")
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .description(request.getDescription() != null ? request.getDescription() : "Wallet Top-up")
                .build();
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/payment/verify")
    @Operation(summary = "Verify Razorpay payment signature")
    public ResponseEntity<PaymentVerificationResponse> verifyPayment(
            Authentication authentication,
            @Valid @RequestBody RazorpayPaymentVerificationRequest request) {
        Long userId = getUserIdFromAuth(authentication);
        log.info("Verifying Razorpay payment for userId: {}, orderId: {}", userId, request.getOrderId());
        
        boolean isValid = razorpayService.verifyPayment(request.getPaymentId(), request.getOrderId(), request.getSignature());
        
        PaymentVerificationResponse response = PaymentVerificationResponse.builder()
                .verified(isValid)
                .message(isValid ? "Payment verified successfully. You can now complete the topup." 
                                 : "Payment verification failed. Please try again.")
                .paymentId(request.getPaymentId())
                .orderId(request.getOrderId())
                .build();
        
        if (!isValid) {
            return ResponseEntity.status(400).body(response);
        }
        
        log.info("Payment verified successfully for userId: {}", userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/payment/order/{orderId}")
    @Operation(summary = "Fetch Razorpay order details for proof/audit")
    public ResponseEntity<RazorpayOrderDetailsResponse> getPaymentOrderDetails(
            Authentication authentication,
            @PathVariable String orderId) {
        Long userId = getUserIdFromAuth(authentication);
        log.info("Fetching Razorpay order details for userId: {}, orderId: {}", userId, orderId);
        return ResponseEntity.ok(razorpayService.getOrderDetails(orderId));
    }
}

