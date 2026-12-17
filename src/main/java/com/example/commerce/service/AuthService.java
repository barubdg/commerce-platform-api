package com.example.commerce.service;

import com.example.commerce.dto.request.*;
import com.example.commerce.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
