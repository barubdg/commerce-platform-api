package com.example.commerce.controller;

import com.example.commerce.dto.response.ProductResponse;
import com.example.commerce.service.CatalogService;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
@Validated
public class ProductController {
    private final CatalogService service;

    public ProductController(CatalogService service) {
        this.service = service;
    }

    @GetMapping
    public Page<ProductResponse> all(@RequestParam(required = false) String name,
                                     @RequestParam(required = false) Long categoryId,
                                     @RequestParam(required = false) Boolean available,
                                     @RequestParam(defaultValue = "0") @Min(0) int page,
                                     @RequestParam(defaultValue = "20") @Min(1) int size,
                                     @RequestParam(defaultValue = "createdAt,desc") String sort) {
        String[] parts = sort.split(",", 2);
        Sort ordering = Sort.by(parts.length > 1 && parts[1].equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, parts[0]);
        return service.products(name, categoryId, available, PageRequest.of(page, Math.min(size, 100), ordering));
    }

    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable Long id) {
        return service.product(id);
    }
}
