package com.example.commerce.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.commerce.dto.request.RegisterRequest;
import com.example.commerce.entity.User;
import com.example.commerce.enums.Role;
import com.example.commerce.exception.BusinessException;
import com.example.commerce.mapper.DtoMapper;
import com.example.commerce.repository.UserRepository;
import com.example.commerce.security.jwt.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {
    @Mock
    UserRepository users;
    @Mock
    PasswordEncoder encoder;
    @Mock
    AuthenticationManager authenticationManager;
    @Mock
    JwtService jwt;
    @Mock
    DtoMapper mapper;
    @InjectMocks
    AuthServiceImpl service;

    @Test
    void registrationAlwaysAssignsUserRoleAndHashesPassword() {
        var request = new RegisterRequest("Ada Lovelace", "ADA@example.com", "strong-pass-123");
        when(users.existsByEmailIgnoreCase(request.email())).thenReturn(false);
        when(encoder.encode(request.password())).thenReturn("bcrypt-hash");
        when(users.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwt.generateToken(any(User.class))).thenReturn("signed-token");
        when(mapper.user(any(User.class))).thenReturn(null);

        var response = service.register(request);

        assertEquals("Bearer", response.tokenType());
        assertEquals("signed-token", response.accessToken());
        var captor = org.mockito.ArgumentCaptor.forClass(User.class);
        verify(users).save(captor.capture());
        assertEquals(Role.USER, captor.getValue().getRole());
        assertEquals("bcrypt-hash", captor.getValue().getPasswordHash());
        assertEquals("ada@example.com", captor.getValue().getEmail());
    }

    @Test
    void registrationRejectsDuplicateEmail() {
        var request = new RegisterRequest("Ada", "ada@example.com", "strong-pass-123");
        when(users.existsByEmailIgnoreCase(request.email())).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class, () -> service.register(request));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(users, never()).save(any());
    }
}
