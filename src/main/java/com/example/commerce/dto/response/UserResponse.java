package com.example.commerce.dto.response;

import com.example.commerce.enums.Role;

import java.time.Instant;

public record UserResponse(Long id, String fullName, String email, Role role,
                           Instant createdAt, Instant updatedAt) {
}
