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
    public OtpActionResponse sendOtp(SendOtpRequest request) {
        User user = resolveUserByIdentifier(request.getIdentifier(), request.getChannel());
        String target = request.getChannel() == SendOtpRequest.Channel.EMAIL ? user.getEmail() : user.getPhoneNumber();
        String otp = otpService.generateOtp(request.getChannel().name(), target);

        return OtpActionResponse.builder()
                .success(true)
                .message("OTP sent successfully")
                .channel(request.getChannel().name())
                .target(target)
                .expiresInSeconds(300)
                .demoOtp(otp)
                .build();
    }

    @Transactional
    public OtpActionResponse verifyOtp(VerifyOtpRequest request) {
        User user = resolveUserByIdentifier(request.getIdentifier(), request.getChannel());
        String target = request.getChannel() == VerifyOtpRequest.Channel.EMAIL ? user.getEmail() : user.getPhoneNumber();
        boolean verified = otpService.verifyOtp(request.getChannel().name(), target, request.getOtp());

        if (!verified) {
            throw new InvalidTransactionException("Invalid or expired OTP");
        }

        if (request.getChannel() == VerifyOtpRequest.Channel.EMAIL) {
            user.setEmailVerified(true);
        } else {
            user.setPhoneVerified(true);
        }
        userRepository.save(user);

        return OtpActionResponse.builder()
                .success(true)
                .message(request.getChannel().name() + " verified successfully")
                .channel(request.getChannel().name())
                .target(target)
                .expiresInSeconds(0)
                .build();
    }

    private User resolveUserByIdentifier(String identifier, SendOtpRequest.Channel channel) {
        if (channel == SendOtpRequest.Channel.EMAIL) {
            return userRepository.findByEmail(identifier)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found for email"));
        }
        return userRepository.findByPhoneNumber(identifier)
                .orElseThrow(() -> new ResourceNotFoundException("User not found for phone number"));
    }

    private User resolveUserByIdentifier(String identifier, VerifyOtpRequest.Channel channel) {
        if (channel == VerifyOtpRequest.Channel.EMAIL) {
            return userRepository.findByEmail(identifier)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found for email"));
        }
        return userRepository.findByPhoneNumber(identifier)
                .orElseThrow(() -> new ResourceNotFoundException("User not found for phone number"));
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
