package com.example.commerce.service;

import com.example.commerce.dto.request.CartItemRequest;
import com.example.commerce.dto.request.QuantityRequest;
import com.example.commerce.dto.response.CartResponse;

public interface CartService {
    CartResponse get(String email);

    CartResponse add(String email, CartItemRequest request);

    CartResponse update(String email, Long itemId, QuantityRequest request);

    void remove(String email, Long itemId);

    void clear(String email);
}
