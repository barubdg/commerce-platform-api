package com.example.commerce.service.impl;

import com.example.commerce.dto.response.OrderResponse;
import com.example.commerce.entity.*;
import com.example.commerce.enums.*;
import com.example.commerce.exception.*;
import com.example.commerce.mapper.DtoMapper;
import com.example.commerce.repository.*;
import com.example.commerce.service.OrderService;

import java.math.BigDecimal;
import java.util.*;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderServiceImpl implements OrderService {
    private final ServiceSupport support;
    private final ProductRepository products;
    private final ShoppingCartRepository carts;
    private final DtoMapper mapper;

    public OrderServiceImpl(ServiceSupport support, ProductRepository products,
                            ShoppingCartRepository carts, DtoMapper mapper) {
        this.support = support;
        this.products = products;
        this.carts = carts;
        this.mapper = mapper;
    }

    @Transactional
    public OrderResponse create(String email) {
        User user = support.user(email);
        ShoppingCart cart = support.activeCart(user);
        if (cart.getItems().isEmpty())
            throw new BusinessException("Cannot create an order from an empty cart.", HttpStatus.BAD_REQUEST);

        BigDecimal total = BigDecimal.ZERO;
        Map<Product, Integer> ordered = new LinkedHashMap<>();
        for (CartItem item : cart.getItems()) {
            Product p = products.findByIdForUpdate(item.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
            if (!p.isActive())
                throw new BusinessException("An inactive product is present in the cart.", HttpStatus.CONFLICT);
            if (p.getStockQuantity() < item.getQuantity())
                throw new BusinessException("Insufficient stock for " + p.getName() + ".", HttpStatus.CONFLICT);
            ordered.put(p, item.getQuantity());
            total = total.add(p.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        CustomerOrder order = new CustomerOrder(user, total);
        for (var entry : ordered.entrySet()) {
            Product p = entry.getKey();
            int quantity = entry.getValue();
            p.setStockQuantity(p.getStockQuantity() - quantity);
            order.addItem(new OrderItem(p, p.getName(), p.getPrice(), quantity));
        }
        order.addHistory(new OrderHistory(HistoryEventType.CREATED, null, OrderStatus.PENDING, "Order created."));
        var saved = support.orders.save(order);
        cart.clearItems();
        carts.save(cart);
        return mapper.order(saved);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> mine(String email, Pageable pageable) {
        User user = support.user(email);
        return support.orders.findByUserId(user.getId(), pageable).map(mapper::order);
    }

    @Transactional(readOnly = true)
    public OrderResponse mineById(String email, Long id) {
        User user = support.user(email);
        CustomerOrder order = support.order(id);
        if (!order.getUser().getId().equals(user.getId()))
            throw new BusinessException("You cannot access this order.", HttpStatus.FORBIDDEN);
        return mapper.order(order);
    }

    @Transactional
    public OrderResponse cancel(String email, Long id) {
        User user = support.user(email);
        CustomerOrder order = support.order(id);
        if (!order.getUser().getId().equals(user.getId()))
            throw new BusinessException("You cannot cancel this order.", HttpStatus.FORBIDDEN);
        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CONFIRMED)
            throw new BusinessException("Only PENDING or CONFIRMED orders can be cancelled.", HttpStatus.CONFLICT);
        restoreStock(order);
        OrderStatus previous = order.getStatus();
        order.setStatus(OrderStatus.CANCELLED);
        order.addHistory(new OrderHistory(HistoryEventType.CANCELLED, previous, OrderStatus.CANCELLED, "Cancelled by customer."));
        return mapper.order(support.orders.save(order));
    }

    private void restoreStock(CustomerOrder order) {
        for (OrderItem item : order.getItems()) {
            if (item.getProduct() == null) continue;
            Product p = products.findByIdForUpdate(item.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found while restoring stock."));
            p.setStockQuantity(Math.addExact(p.getStockQuantity(), item.getQuantity()));
        }
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> all(OrderStatus status, Pageable pageable) {
        return (status == null ? support.orders.findAll(pageable) : support.orders.findByStatus(status, pageable)).map(mapper::order);
    }

    @Transactional(readOnly = true)
    public OrderResponse adminById(Long id) {
        return mapper.order(support.order(id));
    }

    @Transactional
    public OrderResponse changeStatus(Long id, OrderStatus next) {
        CustomerOrder order = support.order(id);
        OrderStatus current = order.getStatus();
        boolean valid = switch (current) {
            case PENDING -> next == OrderStatus.CONFIRMED || next == OrderStatus.CANCELLED;
            case CONFIRMED -> next == OrderStatus.PROCESSING || next == OrderStatus.CANCELLED;
            case PROCESSING -> next == OrderStatus.SHIPPED;
            case SHIPPED -> next == OrderStatus.DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
        if (!valid)
            throw new BusinessException("Invalid order status transition: " + current + " -> " + next, HttpStatus.CONFLICT);
        if (next == OrderStatus.CANCELLED) restoreStock(order);
        order.setStatus(next);
        order.addHistory(new OrderHistory(next == OrderStatus.CANCELLED ? HistoryEventType.CANCELLED : HistoryEventType.STATUS_CHANGED,
                current, next, "Status changed by administrator."));
        return mapper.order(support.orders.save(order));
    }
}
