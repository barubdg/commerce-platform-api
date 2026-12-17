package com.example.commerce.controller;

import com.example.commerce.dto.response.CategoryResponse;
import com.example.commerce.service.CatalogService;

import java.util.List;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {
    private final CatalogService service;

    public CategoryController(CatalogService service) {
        this.service = service;
    }

    @GetMapping
    public List<CategoryResponse> all() {
        return service.categories();
    }

    @GetMapping("/{id}")
    public CategoryResponse get(@PathVariable Long id) {
        return service.category(id);
    }
}
