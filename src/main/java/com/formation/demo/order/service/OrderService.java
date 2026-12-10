package com.formation.demo.order.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.formation.demo.order.controllers.repository.OrderRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    public Order createOrder(Order order) {
        return orderRepository.save(order);
    }

    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }

    public Order updateOrder(Long id, Order order) {
        return orderRepository.update(id, order);
    }

    public List<Order> searchOrders(
            String customerName,
            OrderStatus status,
            LocalDateTime date,
            BigDecimal minAmount,
            BigDecimal maxAmount) {
        return orderRepository.findAll().stream()
                .filter(order -> customerName == null ||
                        order.customerName().toLowerCase()
                                .contains(customerName.toLowerCase()))
                .filter(order -> date == null || order.createdAt().isEqual(date))
                .filter(order -> status == null || order.status() == status)
                .filter(order -> minAmount == null ||
                        order.totalAmount().compareTo(minAmount) >= 0)
                .filter(order -> maxAmount == null ||
                        order.totalAmount().compareTo(maxAmount) <= 0)
                .toList();
    }
}
