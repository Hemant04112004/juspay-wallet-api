package com.juspay.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@Builder
public class TopupRequest {
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    private String idempotencyKey;

    private String razorpayOrderId;

    public TopupRequest(BigDecimal amount, String idempotencyKey) {
        this(amount, idempotencyKey, null);
    }

    public TopupRequest(BigDecimal amount, String idempotencyKey, String razorpayOrderId) {
        this.amount = amount;
        this.idempotencyKey = idempotencyKey;
        this.razorpayOrderId = razorpayOrderId;
    }
}
