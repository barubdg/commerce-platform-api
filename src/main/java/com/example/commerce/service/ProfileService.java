package com.example.commerce.service;

import com.example.commerce.dto.request.UpdateProfileRequest;
import com.example.commerce.dto.response.UserResponse;

public interface ProfileService {
    UserResponse me(String email);

    UserResponse update(String email, UpdateProfileRequest request);
}
