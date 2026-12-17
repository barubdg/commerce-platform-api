package com.example.commerce.controller;

import com.example.commerce.dto.response.OrderResponse;
import com.example.commerce.service.OrderService;

import java.security.Principal;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(Principal p) {
        return service.create(p.getName());
    }

    @GetMapping
    public Page<OrderResponse> mine(Principal p,
                                    @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return service.mine(p.getName(), PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100), Sort.by("createdAt").descending()));
    }

    @GetMapping("/{id}")
    public OrderResponse get(Principal p, @PathVariable Long id) {
        return service.mineById(p.getName(), id);
    }

    @PatchMapping("/{id}/cancel")
    public OrderResponse cancel(Principal p, @PathVariable Long id) {
        return service.cancel(p.getName(), id);
    }
}
