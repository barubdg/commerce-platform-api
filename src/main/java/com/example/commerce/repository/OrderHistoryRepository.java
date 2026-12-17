package com.example.commerce.repository;

import com.example.commerce.entity.OrderHistory;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderHistoryRepository extends JpaRepository<OrderHistory, Long> {
    List<OrderHistory> findByOrderIdOrderByCreatedAtAsc(Long orderId);
}
