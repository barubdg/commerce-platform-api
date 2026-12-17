package com.example.commerce.repository;

import com.example.commerce.entity.ShoppingCart;
import com.example.commerce.enums.CartStatus;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

public interface ShoppingCartRepository extends JpaRepository<ShoppingCart, Long> {
    @EntityGraph(attributePaths = {"items", "items.product", "items.product.category"})
    Optional<ShoppingCart> findFirstByUserIdAndStatusOrderByCreatedAtDesc(Long userId, CartStatus status);
}
