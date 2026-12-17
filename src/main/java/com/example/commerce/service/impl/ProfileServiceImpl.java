package com.example.commerce.service.impl;

import com.example.commerce.dto.request.UpdateProfileRequest;
import com.example.commerce.dto.response.UserResponse;
import com.example.commerce.exception.BusinessException;
import com.example.commerce.mapper.DtoMapper;
import com.example.commerce.repository.UserRepository;
import com.example.commerce.service.ProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileServiceImpl implements ProfileService {
    private final ServiceSupport support;
    private final UserRepository users;
    private final DtoMapper mapper;

    public ProfileServiceImpl(ServiceSupport support, UserRepository users, DtoMapper mapper) {
        this.support = support;
        this.users = users;
        this.mapper = mapper;
    }

    public UserResponse me(String email) {
        return mapper.user(support.user(email));
    }

    @Transactional
    public UserResponse update(String email, UpdateProfileRequest request) {
        var user = support.user(email);
        if (request.fullName() != null) user.setFullName(request.fullName().trim());
        if (request.email() != null && !request.email().equalsIgnoreCase(user.getEmail())) {
            if (users.existsByEmailIgnoreCase(request.email()))
                throw new BusinessException("Email is already registered.", HttpStatus.CONFLICT);
            user.setEmail(request.email().trim().toLowerCase());
        }
        return mapper.user(users.save(user));
    }
}
