package com.juspay.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserLoginResponse {
    private Long id;
    private String email;
    private String fullName;
    private String phoneNumber;
    private Boolean emailVerified;
    private Boolean phoneVerified;
    private String accessToken;
    private String refreshToken;
    private Long expiresIn;
}
