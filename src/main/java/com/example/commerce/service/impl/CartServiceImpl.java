package com.example.commerce.service.impl;

import com.example.commerce.dto.request.*;
import com.example.commerce.dto.response.CartResponse;
import com.example.commerce.entity.*;
import com.example.commerce.exception.*;
import com.example.commerce.mapper.DtoMapper;
import com.example.commerce.repository.*;
import com.example.commerce.service.CartService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartServiceImpl implements CartService {
    private final ServiceSupport support;
    private final ProductRepository products;
    private final CartItemRepository items;
    private final DtoMapper mapper;

    public CartServiceImpl(ServiceSupport support, ProductRepository products, CartItemRepository items, DtoMapper mapper) {
        this.support = support;
        this.products = products;
        this.items = items;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public CartResponse get(String email) {
        var user = support.user(email);
        var cart = support.carts.findFirstByUserIdAndStatusOrderByCreatedAtDesc(user.getId(), com.example.commerce.enums.CartStatus.ACTIVE)
                .orElseGet(() -> new ShoppingCart(user));
        return mapper.cart(cart);
    }

    @Transactional
    public CartResponse add(String email, CartItemRequest r) {
        var cart = support.activeCart(support.user(email));
        Product p = products.findByIdForUpdate(r.productId()).orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        if (!p.isActive())
            throw new BusinessException("Inactive products cannot be added to the cart.", HttpStatus.BAD_REQUEST);
        var existing = cart.getItems().stream().filter(i -> i.getProduct().getId().equals(p.getId())).findFirst();
        int quantity = existing.map(i -> i.getQuantity() + r.quantity()).orElse(r.quantity());
        if (quantity > p.getStockQuantity()) throw new BusinessException("Insufficient stock.", HttpStatus.CONFLICT);
        if (existing.isPresent()) existing.get().setQuantity(quantity);
        else cart.addItem(new CartItem(p, quantity));
        return mapper.cart(support.carts.save(cart));
    }

    @Transactional
    public CartResponse update(String email, Long itemId, QuantityRequest r) {
        var cart = support.activeCart(support.user(email));
        var item = items.findByIdAndCartId(itemId, cart.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found."));
        Product p = products.findByIdForUpdate(item.getProduct().getId()).orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        if (!p.isActive())
            throw new BusinessException("Inactive products cannot remain in the cart.", HttpStatus.BAD_REQUEST);
        if (r.quantity() > p.getStockQuantity())
            throw new BusinessException("Insufficient stock.", HttpStatus.CONFLICT);
        item.setQuantity(r.quantity());
        return mapper.cart(support.carts.save(cart));
    }

    @Transactional
    public void remove(String email, Long itemId) {
        var cart = support.activeCart(support.user(email));
        var item = items.findByIdAndCartId(itemId, cart.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found."));
        cart.removeItem(item);
        support.carts.save(cart);
    }

    @Transactional
    public void clear(String email) {
        var cart = support.activeCart(support.user(email));
        cart.clearItems();
        support.carts.save(cart);
    }
}
