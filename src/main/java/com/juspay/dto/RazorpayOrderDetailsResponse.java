package com.juspay.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RazorpayOrderDetailsResponse {

    private String orderId;
    private Long amount;
    private String currency;
    private String status;
    private String receipt;
    private String createdAt;
}
