package com.juspay.wallet.service;

import com.juspay.exception.InvalidTransactionException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@juspay.com}")
    private String fromEmail;

    public void sendOtpEmail(String toEmail, String otp, int expiryMinutes) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Your Juspay Wallet Email Verification OTP");
            message.setText(buildEmailBody(otp, expiryMinutes));

            mailSender.send(message);
            log.info("Email OTP sent successfully to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send email OTP to: {}", toEmail, e);
            if (e instanceof MailAuthenticationException) {
                throw new InvalidTransactionException("Email OTP failed: Gmail SMTP authentication failed. Please verify spring.mail.username and Gmail App Password.");
            }
            throw new InvalidTransactionException("Email OTP failed: " + e.getMessage());
        }
    }

    private String buildEmailBody(String otp, int expiryMinutes) {
        return String.format(
            "Hello,\n\n" +
            "Your Juspay Wallet email verification OTP is: %s\n\n" +
            "This OTP will expire in %d minutes.\n\n" +
            "If you didn't request this OTP, please ignore this email.\n\n" +
            "Best regards,\n" +
            "Juspay Team",
            otp, expiryMinutes
        );
    }
}
