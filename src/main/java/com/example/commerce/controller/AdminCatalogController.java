package com.example.commerce.controller;

import com.example.commerce.dto.request.*;
import com.example.commerce.dto.response.*;
import com.example.commerce.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminCatalogController {
    private final CatalogService service;

    public AdminCatalogController(CatalogService service) {
        this.service = service;
    }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse createCategory(@Valid @RequestBody CategoryRequest r) {
        return service.createCategory(r);
    }

    @PutMapping("/categories/{id}")
    public CategoryResponse updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest r) {
        return service.updateCategory(id, r);
    }

    @PatchMapping("/categories/{id}/status")
    public CategoryResponse categoryStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest r) {
        return service.categoryStatus(id, r.active());
    }

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@Valid @RequestBody ProductRequest r) {
        return service.createProduct(r);
    }

    @PutMapping("/products/{id}")
    public ProductResponse updateProduct(@PathVariable Long id, @Valid @RequestBody ProductUpdateRequest r) {
        return service.updateProduct(id, r);
    }

    @PatchMapping("/products/{id}/status")
    public ProductResponse productStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest r) {
        return service.productStatus(id, r.active());
    }
}
