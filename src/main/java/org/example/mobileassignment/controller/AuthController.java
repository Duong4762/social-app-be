package org.example.mobileassignment.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.mobileassignment.dto.request.ChangePasswordRequest;
import org.example.mobileassignment.dto.request.LoginRequest;
import org.example.mobileassignment.dto.request.RefreshTokenRequest;
import org.example.mobileassignment.dto.request.RegisterRequest;
import org.example.mobileassignment.dto.response.AuthResponse;
import org.example.mobileassignment.dto.response.GeneralResponse;
import org.example.mobileassignment.dto.response.UserResponse;
import org.example.mobileassignment.entity.User;
import org.example.mobileassignment.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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

    @PostMapping("/refresh")
    public GeneralResponse<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        AuthResponse authResponse = authService.refresh(request.getRefreshToken());
        return GeneralResponse.success(HttpStatus.OK.value(), "Token refreshed successfully", authResponse);
    }

    @PostMapping("/logout")
    public GeneralResponse<Void> logout(@Valid @RequestBody RefreshTokenRequest request,
                                        @AuthenticationPrincipal User currentUser) {
        authService.logout(request.getRefreshToken(), currentUser);
        return GeneralResponse.success(HttpStatus.OK.value(), "Logged out successfully", null);
    }

    @PostMapping("/change-password")
    public GeneralResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request,
                                                @AuthenticationPrincipal User currentUser) {
        authService.changePassword(request, currentUser);
        return GeneralResponse.success(HttpStatus.OK.value(), "Password changed successfully", null);
    }
}
