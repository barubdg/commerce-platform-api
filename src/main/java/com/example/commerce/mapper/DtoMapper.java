package com.example.commerce.mapper;

import com.example.commerce.dto.response.*;
import com.example.commerce.entity.*;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class DtoMapper {
    public UserResponse user(User u) {
        return new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getRole(), u.getCreatedAt(), u.getUpdatedAt());
    }

    public CategoryResponse category(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getDescription(), c.isActive(), c.getCreatedAt(), c.getUpdatedAt());
    }

    public ProductResponse product(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getDescription(), p.getSku(), p.getPrice(),
                p.getStockQuantity(), p.isActive(), p.getCategory().getId(), p.getCategory().getName(),
                p.getCreatedAt(), p.getUpdatedAt());
    }

    public CartResponse cart(ShoppingCart c) {
        List<CartItemResponse> items = c.getItems().stream().map(i -> new CartItemResponse(
                i.getId(), i.getProduct().getId(), i.getProduct().getName(), i.getProduct().getSku(),
                i.getProduct().getPrice(), i.getQuantity(),
                i.getProduct().getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))).toList();
        BigDecimal total = items.stream().map(CartItemResponse::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(c.getId(), items, total);
    }

    public OrderResponse order(CustomerOrder o) {
        var items = o.getItems().stream().map(i -> new OrderItemResponse(i.getId(),
                i.getProduct() == null ? null : i.getProduct().getId(), i.getProductNameSnapshot(),
                i.getUnitPrice(), i.getQuantity(), i.getSubtotal())).toList();
        var history = o.getHistory().stream().map(h -> new OrderHistoryResponse(h.getId(), h.getEventType(),
                h.getFromStatus(), h.getToStatus(), h.getNote(), h.getCreatedAt())).toList();
        return new OrderResponse(o.getId(), o.getUser().getId(), o.getStatus(), o.getTotalAmount(),
                items, history, o.getCreatedAt(), o.getUpdatedAt());
    }
}
