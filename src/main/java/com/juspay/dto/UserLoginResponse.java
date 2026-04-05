package com.juspay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginResponse {
    private Long id;
    private String email;
    private String fullName;
    private String accessToken;
    private String refreshToken;
    private Long expiresIn;
}
