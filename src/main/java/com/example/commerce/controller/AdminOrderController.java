package com.example.commerce.controller;

import com.example.commerce.dto.request.OrderStatusRequest;
import com.example.commerce.dto.response.OrderResponse;
import com.example.commerce.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/orders")
public class AdminOrderController {
    private final OrderService service;

    public AdminOrderController(OrderService service) {
        this.service = service;
    }

    @GetMapping
    public Page<OrderResponse> all(@RequestParam(required = false) com.example.commerce.enums.OrderStatus status,
                                   @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return service.all(status, PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100), Sort.by("createdAt").descending()));
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable Long id) {
        return service.adminById(id);
    }

    @PatchMapping("/{id}/status")
    public OrderResponse status(@PathVariable Long id, @Valid @RequestBody OrderStatusRequest r) {
        return service.changeStatus(id, r.status());
    }
}
