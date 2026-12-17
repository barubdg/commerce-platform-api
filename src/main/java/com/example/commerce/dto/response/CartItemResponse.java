package com.example.commerce.dto.response;

import java.math.BigDecimal;

public record CartItemResponse(Long id, Long productId, String productName, String sku,
                               BigDecimal unitPrice, int quantity, BigDecimal subtotal) {
}
