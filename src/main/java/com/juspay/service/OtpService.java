package com.juspay.service;

import com.juspay.exception.InvalidTransactionException;
import com.juspay.wallet.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Slf4j
@RequiredArgsConstructor
public class OtpService {

    private final EmailService emailService;

    private static class OtpEntry {
        private final String otp;
        private final LocalDateTime expiresAt;

        private OtpEntry(String otp, LocalDateTime expiresAt) {
            this.otp = otp;
            this.expiresAt = expiresAt;
        }
    }

    private final Map<String, OtpEntry> otpStore = new ConcurrentHashMap<>();
    private static final int OTP_EXPIRY_MINUTES = 5;

    public String generateOtp(String channel, String identifier) {
        String otp = String.format("%06d", ThreadLocalRandom.current().nextInt(0, 1_000_000));
        String key = buildKey(channel, identifier);
        otpStore.put(key, new OtpEntry(otp, LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES)));
        
        // Send OTP via email or SMS
        try {
            if ("EMAIL".equalsIgnoreCase(channel)) {
                emailService.sendOtpEmail(identifier, otp, OTP_EXPIRY_MINUTES);
                log.info("Email OTP generated successfully for: {}", identifier);
            } else {
                throw new IllegalArgumentException("Only EMAIL OTP is enabled");
            }
        } catch (Exception e) {
            log.error("Failed to send OTP for channel: {} and identifier: {}", channel, identifier, e);
            // Remove from store if sending failed
            otpStore.remove(key);
            if (e instanceof InvalidTransactionException) {
                throw (InvalidTransactionException) e;
            }
            throw new InvalidTransactionException("Failed to send OTP: " + e.getMessage());
        }
        
        return otp;
    }

    public boolean verifyOtp(String channel, String identifier, String otp) {
        String key = buildKey(channel, identifier);
        OtpEntry entry = otpStore.get(key);
        if (entry == null) {
            return false;
        }
        if (LocalDateTime.now().isAfter(entry.expiresAt)) {
            otpStore.remove(key);
            return false;
        }
        boolean matched = entry.otp.equals(otp);
        if (matched) {
            otpStore.remove(key);
        }
        return matched;
    }

    private String buildKey(String channel, String identifier) {
        return channel.toUpperCase() + ":" + identifier.trim().toLowerCase();
    }
}
