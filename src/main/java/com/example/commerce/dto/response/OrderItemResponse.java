package com.example.commerce.dto.response;

import java.math.BigDecimal;

public record OrderItemResponse(Long id, Long productId, String productNameSnapshot,
                                BigDecimal unitPrice, int quantity, BigDecimal subtotal) {
}
