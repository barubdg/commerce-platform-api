package com.example.commerce.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.commerce.dto.request.ProductUpdateRequest;
import com.example.commerce.entity.Category;
import com.example.commerce.entity.Product;
import com.example.commerce.exception.BusinessException;
import com.example.commerce.mapper.DtoMapper;
import com.example.commerce.repository.CategoryRepository;
import com.example.commerce.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class CatalogServiceImplTest {
    @Mock
    CategoryRepository categories;
    @Mock
    ProductRepository products;
    @Mock
    ServiceSupport support;
    @Mock
    DtoMapper mapper;
    @InjectMocks
    CatalogServiceImpl service;

    @Test
    void productUpdateDoesNotChangeStockQuantity() {
        Category category = new Category("Books", "Reading");
        Product product = new Product("Old name", "Old description", "BOOK-1",
                new BigDecimal("10.00"), 17, category);
        when(support.product(1L)).thenReturn(product);
        when(support.category(2L)).thenReturn(category);
        when(products.existsBySkuIgnoreCase("BOOK-1")).thenReturn(false);
        when(products.save(product)).thenReturn(product);
        when(mapper.product(product)).thenReturn(null);

        service.updateProduct(1L, new ProductUpdateRequest("New name", "New description",
                "BOOK-1", new BigDecimal("12.50"), 2L));

        assertEquals(17, product.getStockQuantity());
        assertEquals("New name", product.getName());
        assertEquals(new BigDecimal("12.50"), product.getPrice());
    }

    @Test
    void productUpdateRejectsDuplicateSku() {
        Category category = new Category("Books", "Reading");
        Product product = new Product("Book", null, "SKU-1", BigDecimal.ONE, 4, category);
        when(support.product(1L)).thenReturn(product);
        when(products.existsBySkuIgnoreCase("SKU-2")).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class, () -> service.updateProduct(
                1L, new ProductUpdateRequest("Book", null, "SKU-2", BigDecimal.ONE, 1L)));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(products, never()).save(any());
    }
}
