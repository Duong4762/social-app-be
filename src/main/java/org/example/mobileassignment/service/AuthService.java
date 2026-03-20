package org.example.mobileassignment.service;

import org.example.mobileassignment.dto.request.ChangePasswordRequest;
import org.example.mobileassignment.dto.request.LoginRequest;
import org.example.mobileassignment.dto.request.RegisterRequest;
import org.example.mobileassignment.dto.response.AuthResponse;
import org.example.mobileassignment.dto.response.UserResponse;
import org.example.mobileassignment.entity.User;

public interface AuthService {

    UserResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refresh(String refreshToken);

    void logout(String refreshToken, User currentUser);

    void changePassword(ChangePasswordRequest request, User currentUser);
}
