package com.example.commerce.service;

import com.example.commerce.dto.response.OrderResponse;
import com.example.commerce.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {
    OrderResponse create(String email);

    Page<OrderResponse> mine(String email, Pageable pageable);

    OrderResponse mineById(String email, Long id);

    OrderResponse cancel(String email, Long id);

    Page<OrderResponse> all(OrderStatus status, Pageable pageable);

    OrderResponse adminById(Long id);

    OrderResponse changeStatus(Long id, OrderStatus status);
}
