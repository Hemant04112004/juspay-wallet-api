package com.juspay.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OtpActionResponse {
    private boolean success;
    private String message;
    private String channel;
    private String target;
    private long expiresInSeconds;
    private String demoOtp;
}
