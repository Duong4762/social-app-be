package org.example.mobileassignment.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.mobileassignment.dto.request.LoginRequest;
import org.example.mobileassignment.dto.request.RegisterRequest;
import org.example.mobileassignment.dto.response.AuthResponse;
import org.example.mobileassignment.dto.response.GeneralResponse;
import org.example.mobileassignment.dto.response.UserResponse;
import org.example.mobileassignment.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public GeneralResponse<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse userResponse = authService.register(request);
        return GeneralResponse.success(HttpStatus.CREATED.value(), "User registered successfully", userResponse);
    }

    @PostMapping("/login")
    public GeneralResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse authResponse = authService.login(request);
        return GeneralResponse.success(HttpStatus.OK.value(), "Login successfully", authResponse);
    }
}
