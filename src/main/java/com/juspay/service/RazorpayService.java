package com.juspay.service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import com.juspay.dto.RazorpayOrderDetailsResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Slf4j
@RequiredArgsConstructor
public class RazorpayService {

    @Value("${razorpay.key-id}")
    private String keyId;

    @Value("${razorpay.key-secret}")
    private String keySecret;

    private RazorpayClient razorpayClient;

    public String getKeyId() {
        return keyId;
    }

    private RazorpayClient getClient() {
        if (razorpayClient == null) {
            try {
                razorpayClient = new RazorpayClient(keyId, keySecret);
            } catch (Exception e) {
                log.error("Failed to initialize Razorpay client", e);
                throw new RuntimeException("Razorpay service unavailable");
            }
        }
        return razorpayClient;
    }

    public String createOrder(BigDecimal amount, String description) {
        try {
            RazorpayClient client = getClient();
            
            JSONObject orderRequest = new JSONObject();
            // Amount in paise (1 INR = 100 paise)
            orderRequest.put("amount", amount.multiply(BigDecimal.valueOf(100)).longValue());
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", "receipt_" + System.currentTimeMillis());
            orderRequest.put("description", description != null ? description : "Wallet Top-up");

            Order order = client.orders.create(orderRequest);
            String orderId = order.<String>get("id");
            log.info("Razorpay order created: {}", orderId);
            return orderId;
        } catch (Exception e) {
            log.error("Failed to create Razorpay order for amount: {}", amount, e);
            throw new RuntimeException("Failed to create payment order: " + e.getMessage());
        }
    }

    public boolean verifyPayment(String paymentId, String orderId, String signature) {
        try {
            String payload = orderId + "|" + paymentId;
            boolean isValid = Utils.verifySignature(payload, signature, keySecret);
            if (isValid) {
                log.info("Payment signature verified: paymentId={}, orderId={}", paymentId, orderId);
            } else {
                log.warn("Payment signature verification failed: paymentId={}, orderId={}", paymentId, orderId);
            }
            return isValid;
        } catch (Exception e) {
            log.error("Error verifying payment signature: paymentId={}, orderId={}", paymentId, orderId, e);
            return false;
        }
    }

    public RazorpayOrderDetailsResponse getOrderDetails(String orderId) {
        try {
            RazorpayClient client = getClient();
            Order order = client.orders.fetch(orderId);
            Object createdAtObj = order.get("created_at");

            return RazorpayOrderDetailsResponse.builder()
                    .orderId(order.<String>get("id"))
                    .amount(((Number) order.get("amount")).longValue())
                    .currency(order.<String>get("currency"))
                    .status(order.<String>get("status"))
                    .receipt(order.<String>get("receipt"))
                .createdAt(createdAtObj == null ? null : createdAtObj.toString())
                    .build();
        } catch (Exception e) {
            log.error("Failed to fetch Razorpay order details for orderId={}", orderId, e);
            throw new RuntimeException("Failed to fetch Razorpay order details: " + e.getMessage());
        }
    }
}
