package com.example.commerce.dto.response;

import com.example.commerce.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(Long id, Long userId, OrderStatus status, BigDecimal totalAmount,
                            List<OrderItemResponse> items, List<OrderHistoryResponse> history,
                            Instant createdAt, Instant updatedAt) {
}
