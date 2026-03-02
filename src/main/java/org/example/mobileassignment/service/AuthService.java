package org.example.mobileassignment.service;

import org.example.mobileassignment.dto.request.LoginRequest;
import org.example.mobileassignment.dto.request.RegisterRequest;
import org.example.mobileassignment.dto.response.AuthResponse;
import org.example.mobileassignment.dto.response.UserResponse;

public interface AuthService {

    UserResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
