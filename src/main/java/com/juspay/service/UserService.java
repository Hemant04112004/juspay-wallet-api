package com.juspay.service;

import com.juspay.dto.UserLoginRequest;
import com.juspay.dto.UserLoginResponse;
import com.juspay.dto.UserProfileResponse;
import com.juspay.dto.UserRegisterRequest;
import com.juspay.dto.VerifyOtpRequest;
import com.juspay.dto.SendOtpRequest;
import com.juspay.dto.OtpActionResponse;
import com.juspay.entity.User;
import com.juspay.exception.InvalidTransactionException;
import com.juspay.exception.ResourceNotFoundException;
import com.juspay.repository.UserRepository;
import com.juspay.security.JwtTokenProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final OtpService otpService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                      JwtTokenProvider tokenProvider, OtpService otpService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
        this.otpService = otpService;
    }

    @Transactional
    public User registerUser(UserRegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new InvalidTransactionException("Email already registered");
        }

        User user = User.builder()
                .email(request.getEmail())
                .fullName(request.getFullName())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .walletBalance(BigDecimal.ZERO)
                .phoneNumber(request.getPhoneNumber())
                .isActive(true)
                .build();

        return userRepository.save(user);
    }

    public UserLoginResponse login(UserLoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidTransactionException("Invalid credentials");
        }

        if (!user.getIsActive()) {
            throw new InvalidTransactionException("User account is inactive");
        }

        String accessToken = tokenProvider.generateAccessToken(user.getEmail(), user.getId());
        String refreshToken = tokenProvider.generateRefreshToken(user.getEmail(), user.getId());

        return UserLoginResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phoneNumber(user.getPhoneNumber())
                .emailVerified(user.getEmailVerified())
                .phoneVerified(user.getPhoneVerified())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(86400000L / 1000)  // 24 hours in seconds
                .build();
    }

    public UserProfileResponse getCurrentUserProfile(Long userId) {
        User user = getUserById(userId);
        return UserProfileResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phoneNumber(user.getPhoneNumber())
                .emailVerified(user.getEmailVerified())
                .phoneVerified(user.getPhoneVerified())
                .walletBalance(user.getWalletBalance())
                .build();
    }

    @Transactional
    public OtpActionResponse sendOtp(Long userId, SendOtpRequest.Channel channel) {
        if (channel != SendOtpRequest.Channel.EMAIL) {
            throw new InvalidTransactionException("Only EMAIL OTP is enabled");
        }
        User user = getUserById(userId);
        String target = getTargetForSendChannel(user, channel);
        otpService.generateOtp(channel.name(), target);

        return OtpActionResponse.builder()
                .success(true)
                .message("OTP sent successfully to " + maskIdentifier(target))
                .channel(channel.name())
                .target(maskIdentifier(target))
                .expiresInSeconds(300)
                .build();
    }

    private String maskIdentifier(String identifier) {
        if (identifier == null || identifier.length() < 3) {
            return "***";
        }
        // Mask email as: a***@example.com
        if (identifier.contains("@")) {
            String[] parts = identifier.split("@");
            return parts[0].charAt(0) + "***@" + parts[1];
        }
        // Mask phone as: +91****99 (last 2 digits visible)
        return "+" + identifier.substring(0, 2) + "****" + identifier.substring(identifier.length() - 2);
    }

    @Transactional
    public OtpActionResponse verifyOtp(Long userId, VerifyOtpRequest.Channel channel, String otp) {
        if (channel != VerifyOtpRequest.Channel.EMAIL) {
            throw new InvalidTransactionException("Only EMAIL OTP is enabled");
        }
        User user = getUserById(userId);
        String target = getTargetForVerifyChannel(user, channel);
        boolean verified = otpService.verifyOtp(channel.name(), target, otp);

        if (!verified) {
            throw new InvalidTransactionException("Invalid or expired OTP");
        }

        user.setEmailVerified(true);
        userRepository.save(user);

        return OtpActionResponse.builder()
                .success(true)
                .message(channel.name() + " verified successfully")
                .channel(channel.name())
                .target(target)
                .expiresInSeconds(0)
                .build();
    }

    private String getTargetForSendChannel(User user, SendOtpRequest.Channel channel) {
        if (channel != SendOtpRequest.Channel.EMAIL) {
            throw new InvalidTransactionException("Only EMAIL OTP is enabled");
        }
        return user.getEmail();
    }

    private String getTargetForVerifyChannel(User user, VerifyOtpRequest.Channel channel) {
        if (channel != VerifyOtpRequest.Channel.EMAIL) {
            throw new InvalidTransactionException("Only EMAIL OTP is enabled");
        }
        return user.getEmail();
    }

    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Transactional(readOnly = true)
    public BigDecimal getBalance(Long userId) {
        User user = getUserById(userId);
        return user.getWalletBalance();
    }
}
