package com.example.commerce.repository;

import com.example.commerce.entity.Product;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsBySkuIgnoreCase(String sku);

    @Query("select p from Product p where " +
            "(:name is null or lower(p.name) like lower(concat('%', :name, '%'))) and " +
            "(:categoryId is null or p.category.id = :categoryId) and " +
            "(:available is null or (:available = true and p.active = true and p.stockQuantity > 0) or " +
            "(:available = false and (p.active = false or p.stockQuantity = 0)))")
    Page<Product> search(@Param("name") String name, @Param("categoryId") Long categoryId,
                         @Param("available") Boolean available, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id = :id")
    Optional<Product> findByIdForUpdate(@Param("id") Long id);
}
