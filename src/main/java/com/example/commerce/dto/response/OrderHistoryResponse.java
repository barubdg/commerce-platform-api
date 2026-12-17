package com.example.commerce.dto.response;

import com.example.commerce.enums.HistoryEventType;
import com.example.commerce.enums.OrderStatus;

import java.time.Instant;

public record OrderHistoryResponse(Long id, HistoryEventType eventType, OrderStatus fromStatus,
                                   OrderStatus toStatus, String note, Instant createdAt) {
}
