package com.example.commerce.controller;

import com.example.commerce.dto.request.*;
import com.example.commerce.dto.response.CartResponse;
import com.example.commerce.service.CartService;
import jakarta.validation.Valid;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cart")
public class CartController {
    private final CartService service;

    public CartController(CartService service) {
        this.service = service;
    }

    @GetMapping
    public CartResponse get(Principal p) {
        return service.get(p.getName());
    }

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    public CartResponse add(Principal p, @Valid @RequestBody CartItemRequest r) {
        return service.add(p.getName(), r);
    }

    @PatchMapping("/items/{itemId}")
    public CartResponse update(Principal p, @PathVariable Long itemId, @Valid @RequestBody QuantityRequest r) {
        return service.update(p.getName(), itemId, r);
    }

    @DeleteMapping("/items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(Principal p, @PathVariable Long itemId) {
        service.remove(p.getName(), itemId);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clear(Principal p) {
        service.clear(p.getName());
    }
}
