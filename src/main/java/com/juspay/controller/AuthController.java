package com.juspay.controller;

import com.juspay.dto.UserLoginRequest;
import com.juspay.dto.UserLoginResponse;
import com.juspay.dto.UserRegisterRequest;
import com.juspay.entity.User;
import com.juspay.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "User registration and login endpoints")
@Slf4j
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<User> register(@Valid @RequestBody UserRegisterRequest request) {
        log.info("User registration request for email: {}", request.getEmail());
        User user = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @PostMapping("/login")
    @Operation(summary = "Login user and get JWT token")
    public ResponseEntity<UserLoginResponse> login(@Valid @RequestBody UserLoginRequest request) {
        log.info("User login request for email: {}", request.getEmail());
        UserLoginResponse response = userService.login(request);
        return ResponseEntity.ok(response);
    }
}
