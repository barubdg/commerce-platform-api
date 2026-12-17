package com.example.commerce.service.impl;

import com.example.commerce.dto.request.*;
import com.example.commerce.dto.response.*;
import com.example.commerce.entity.*;
import com.example.commerce.exception.*;
import com.example.commerce.mapper.DtoMapper;
import com.example.commerce.repository.*;
import com.example.commerce.service.CatalogService;

import java.util.List;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CatalogServiceImpl implements CatalogService {
    private final CategoryRepository categories;
    private final ProductRepository products;
    private final ServiceSupport support;
    private final DtoMapper mapper;

    public CatalogServiceImpl(CategoryRepository categories, ProductRepository products,
                              ServiceSupport support, DtoMapper mapper) {
        this.categories = categories;
        this.products = products;
        this.support = support;
        this.mapper = mapper;
    }

    public List<CategoryResponse> categories() {
        return categories.findAll(Sort.by("name")).stream().map(mapper::category).toList();
    }

    public CategoryResponse category(Long id) {
        return mapper.category(support.category(id));
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest r) {
        if (categories.existsByNameIgnoreCase(r.name()))
            throw new BusinessException("Category name already exists.", HttpStatus.CONFLICT);
        return mapper.category(categories.save(new Category(r.name().trim(), r.description())));
    }

    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest r) {
        Category c = support.category(id);
        if (!c.getName().equalsIgnoreCase(r.name()) && categories.existsByNameIgnoreCase(r.name()))
            throw new BusinessException("Category name already exists.", HttpStatus.CONFLICT);
        c.setName(r.name().trim());
        c.setDescription(r.description());
        return mapper.category(categories.save(c));
    }

    @Transactional
    public CategoryResponse categoryStatus(Long id, boolean active) {
        Category c = support.category(id);
        c.setActive(active);
        return mapper.category(categories.save(c));
    }

    public Page<ProductResponse> products(String name, Long categoryId, Boolean available, Pageable pageable) {
        return products.search(name == null || name.isBlank() ? null : name.trim(), categoryId, available, pageable).map(mapper::product);
    }

    public ProductResponse product(Long id) {
        return mapper.product(support.product(id));
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest r) {
        if (products.existsBySkuIgnoreCase(r.sku()))
            throw new BusinessException("Product SKU already exists.", HttpStatus.CONFLICT);
        Category c = support.category(r.categoryId());
        if (!c.isActive())
            throw new BusinessException("Cannot create a product in an inactive category.", HttpStatus.BAD_REQUEST);
        Product p = new Product(r.name().trim(), r.description(), r.sku().trim(), r.price(), r.stockQuantity(), c);
        return mapper.product(products.save(p));
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductUpdateRequest r) {
        Product p = support.product(id);
        if (!p.getSku().equalsIgnoreCase(r.sku()) && products.existsBySkuIgnoreCase(r.sku()))
            throw new BusinessException("Product SKU already exists.", HttpStatus.CONFLICT);
        Category c = support.category(r.categoryId());
        p.setName(r.name().trim());
        p.setDescription(r.description());
        p.setSku(r.sku().trim());
        p.setPrice(r.price());
        p.setCategory(c);
        return mapper.product(products.save(p));
    }

    @Transactional
    public ProductResponse productStatus(Long id, boolean active) {
        Product p = support.product(id);
        p.setActive(active);
        return mapper.product(products.save(p));
    }
}
