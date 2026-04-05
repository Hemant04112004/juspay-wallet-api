package com.juspay.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OtpService {

    private static class OtpEntry {
        private final String otp;
        private final LocalDateTime expiresAt;

        private OtpEntry(String otp, LocalDateTime expiresAt) {
            this.otp = otp;
            this.expiresAt = expiresAt;
        }
    }

    private final Map<String, OtpEntry> otpStore = new ConcurrentHashMap<>();

    public String generateOtp(String channel, String identifier) {
        String otp = String.format("%06d", ThreadLocalRandom.current().nextInt(0, 1_000_000));
        String key = buildKey(channel, identifier);
        otpStore.put(key, new OtpEntry(otp, LocalDateTime.now().plusMinutes(5)));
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
