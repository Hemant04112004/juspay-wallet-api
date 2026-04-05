package com.juspay.wallet.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SmsService {

    /**
     * Mock SMS Service - Logs OTP to console/logs instead of sending via a paid SMS gateway
     * In production, integrate with Twilio, Fast2SMS, AWS SNS, etc.
     * For now, the OTP is displayed in logs for testing purposes.
     */
    public void sendOtpSms(String phoneNumber, String otp, int expiryMinutes) {
        try {
            // Log OTP to console & logs (completely free)
            log.warn("========================================");
            log.warn("SMS OTP SENT (Mock/Free)");
            log.warn("Phone: {}", phoneNumber);
            log.warn("OTP: {}", otp);
            log.warn("Expires in: {} minutes", expiryMinutes);
            log.warn("========================================");
            
            // Also log to System.out so it appears in Docker logs
            System.out.println("\n" +
                "╔════════════════════════════════════════╗\n" +
                "║     SMS OTP SENT (TEST/FREE MODE)     ║\n" +
                "╠════════════════════════════════════════╣\n" +
                "║ Phone: " + String.format("%-31s", phoneNumber) + "║\n" +
                "║ OTP:   " + String.format("%-31s", otp) + "║\n" +
                "║ Expires In: " + String.format("%-23s", expiryMinutes + " minutes") + "║\n" +
                "╚════════════════════════════════════════╝\n");
        } catch (Exception e) {
            log.error("Failed to log SMS OTP for: {}", phoneNumber, e);
            throw new RuntimeException("Could not process SMS OTP: " + e.getMessage());
        }
    }
}
