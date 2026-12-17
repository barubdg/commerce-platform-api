package com.example.commerce.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductRequest(@NotBlank @Size(max = 160) String name,
                             @Size(max = 2000) String description,
                             @NotBlank @Size(max = 64) String sku,
                             @NotNull @DecimalMin("0.00") @Digits(integer = 17, fraction = 2) BigDecimal price,
                             @NotNull @PositiveOrZero Integer stockQuantity,
                             @NotNull Long categoryId) {
}
