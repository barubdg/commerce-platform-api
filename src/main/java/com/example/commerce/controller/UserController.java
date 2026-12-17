package com.example.commerce.controller;

import com.example.commerce.dto.request.UpdateProfileRequest;
import com.example.commerce.dto.response.UserResponse;
import com.example.commerce.service.ProfileService;
import jakarta.validation.Valid;

import java.security.Principal;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final ProfileService service;

    public UserController(ProfileService service) {
        this.service = service;
    }

    @GetMapping("/me")
    public UserResponse me(Principal principal) {
        return service.me(principal.getName());
    }

    @PatchMapping("/me")
    public UserResponse update(Principal principal, @Valid @RequestBody UpdateProfileRequest request) {
        return service.update(principal.getName(), request);
    }
}
