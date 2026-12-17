package com.example.commerce.service.impl;

import com.example.commerce.entity.*;
import com.example.commerce.enums.CartStatus;
import com.example.commerce.exception.ResourceNotFoundException;
import com.example.commerce.repository.*;
import org.springframework.stereotype.Component;

@Component
class ServiceSupport {
    final UserRepository users;
    final ShoppingCartRepository carts;
    final ProductRepository products;
    final CategoryRepository categories;
    final CustomerOrderRepository orders;

    ServiceSupport(UserRepository users, ShoppingCartRepository carts, ProductRepository products,
                   CategoryRepository categories, CustomerOrderRepository orders) {
        this.users = users;
        this.carts = carts;
        this.products = products;
        this.categories = categories;
        this.orders = orders;
    }

    User user(String email) {
        return users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    ShoppingCart activeCart(User user) {
        return carts.findFirstByUserIdAndStatusOrderByCreatedAtDesc(user.getId(), CartStatus.ACTIVE)
                .orElseGet(() -> carts.save(new ShoppingCart(user)));
    }

    Product product(Long id) {
        return products.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found."));
    }

    Category category(Long id) {
        return categories.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category not found."));
    }

    CustomerOrder order(Long id) {
        return orders.findById(id).orElseThrow(() -> new ResourceNotFoundException("Order not found."));
    }
}
