package com.practo.appointmentsystem.controller;

import com.practo.appointmentsystem.dto.ApiResponse;
import com.practo.appointmentsystem.dto.AuthDto.*;
import com.practo.appointmentsystem.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * POST /api/auth/register
     * Register a new patient or doctor.
     *
     * Request:  { "fullName": "John", "email": "john@mail.com", "password": "pass1234", "phone": "9876543210", "role": "PATIENT" }
     * Response: { "accessToken": "...", "refreshToken": "...", "tokenType": "Bearer", "userId": 1, "email": "...", "role": "PATIENT" }
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Registration successful", response));
    }

    /**
     * POST /api/auth/login
     * Authenticate and receive JWT tokens.
     *
     * Request:  { "email": "john@mail.com", "password": "pass1234" }
     * Response: { "accessToken": "...", "refreshToken": "...", ... }
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    /**
     * POST /api/auth/refresh
     * Get a new access token using a refresh token.
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        AuthResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
