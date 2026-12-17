package com.example.commerce.service;

import com.example.commerce.dto.request.*;
import com.example.commerce.dto.response.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CatalogService {
    List<CategoryResponse> categories();

    CategoryResponse category(Long id);

    CategoryResponse createCategory(CategoryRequest request);

    CategoryResponse updateCategory(Long id, CategoryRequest request);

    CategoryResponse categoryStatus(Long id, boolean active);

    Page<ProductResponse> products(String name, Long categoryId, Boolean available, Pageable pageable);

    ProductResponse product(Long id);

    ProductResponse createProduct(ProductRequest request);

    ProductResponse updateProduct(Long id, ProductUpdateRequest request);

    ProductResponse productStatus(Long id, boolean active);
}
