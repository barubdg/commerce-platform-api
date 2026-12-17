package com.example.commerce.dto.response;

public record AuthResponse(String tokenType, String accessToken, UserResponse user) {
}
