package com.formation.demo.order.controllers.repository;

import com.formation.demo.order.service.Order;
import com.formation.demo.order.service.OrderStatus;

import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class OrderRepository {

    private final Map<Long, Order> orders = new ConcurrentHashMap<>();

    private final AtomicLong idGenerator = new AtomicLong();

    public OrderRepository() {
        save(new Order(
                null, "Jean Dupont", OrderStatus.PENDING,
                new BigDecimal("149.99"), LocalDateTime.now()));

        save(new Order(
                null, "Marie Martin", OrderStatus.CONFIRMED,
                new BigDecimal("89.50"), LocalDateTime.now()));

        save(new Order(
                null, "Thomas Bernard", OrderStatus.CANCELLED,
                new BigDecimal("249.00"), LocalDateTime.now()));
    }

    public List<Order> findAll() {
        return List.copyOf(orders.values());
    }

    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(orders.get(id));
    }

    public Order save(Order order) {
        Long id = order.id() != null
                ? order.id()
                : idGenerator.incrementAndGet();

        Order savedOrder = new Order(
                id,
                order.customerName(),
                order.status(),
                order.totalAmount(),
                order.createdAt());

        orders.put(id, savedOrder);

        return savedOrder;
    }

    public Order update(Long id, Order order) {
        if (!orders.containsKey(id)) {
            throw new IllegalArgumentException("Order with id " + id + " does not exist.");
        }

        Order updatedOrder = new Order(
                id,
                order.customerName(),
                order.status(),
                order.totalAmount(),
                order.createdAt());

        orders.put(id, updatedOrder);

        return updatedOrder;
    }

    public void deleteById(Long id) {
        orders.remove(id);
    }
}
