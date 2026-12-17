package com.example.commerce.service.impl;

import com.example.commerce.dto.request.*;
import com.example.commerce.dto.response.*;
import com.example.commerce.entity.User;
import com.example.commerce.enums.Role;
import com.example.commerce.exception.BusinessException;
import com.example.commerce.mapper.DtoMapper;
import com.example.commerce.repository.UserRepository;
import com.example.commerce.security.jwt.JwtService;
import com.example.commerce.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwt;
    private final DtoMapper mapper;

    public AuthServiceImpl(UserRepository users, PasswordEncoder encoder, AuthenticationManager authenticationManager,
                           JwtService jwt, DtoMapper mapper) {
        this.users = users;
        this.encoder = encoder;
        this.authenticationManager = authenticationManager;
        this.jwt = jwt;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (users.existsByEmailIgnoreCase(request.email()))
            throw new BusinessException("Email is already registered.", HttpStatus.CONFLICT);
        User user = users.save(new User(request.fullName().trim(), request.email().trim().toLowerCase(),
                encoder.encode(request.password()), Role.USER));
        return new AuthResponse("Bearer", jwt.generateToken(user), mapper.user(user));
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        User user = users.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        return new AuthResponse("Bearer", jwt.generateToken(user), mapper.user(user));
    }
}
