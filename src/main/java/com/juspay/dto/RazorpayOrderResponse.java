package com.juspay.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RazorpayOrderResponse {

    private String orderId;
    private String key;  // Razorpay API Key (public)
    private BigDecimal amount;
    private String currency;
    private String email;
    private String phoneNumber;
    private String description;
}
