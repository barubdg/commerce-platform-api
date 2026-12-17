package com.example.commerce.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(Long id, String name, String description, String sku,
                              BigDecimal price, int stockQuantity, boolean active,
                              Long categoryId, String categoryName, Instant createdAt, Instant updatedAt) {
}
