package com.example.commerce.repository;

import com.example.commerce.entity.CustomerOrder;
import com.example.commerce.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {
    @EntityGraph(attributePaths = {"items", "history"})
    Page<CustomerOrder> findByUserId(Long userId, Pageable pageable);

    @EntityGraph(attributePaths = {"items", "history"})
    Page<CustomerOrder> findByStatus(OrderStatus status, Pageable pageable);
}
