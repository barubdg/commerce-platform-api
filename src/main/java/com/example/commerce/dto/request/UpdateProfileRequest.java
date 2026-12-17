package com.example.commerce.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(@Size(min = 1, max = 120) String fullName,
                                   @Email @Size(max = 254) String email) {
}
