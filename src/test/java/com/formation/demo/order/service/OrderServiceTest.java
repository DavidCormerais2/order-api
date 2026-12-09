package com.formation.demo.order.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.formation.demo.order.controllers.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {
    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order(
                42L,
                "Test User",
                OrderStatus.PENDING,
                new BigDecimal("123.45"),
                LocalDateTime.now());
    }

    @Test
    void testCreateOrder() {
        when(orderRepository.save(order)).thenReturn(order);

        assertThat(orderService.createOrder(order)).isEqualTo(order);
        verify(orderRepository).save(order);
    }

    @Test
    void testDeleteOrder() {
        orderService.deleteOrder(42L);

        verify(orderRepository).deleteById(42L);
    }

    @Test
    void testGetAllOrders() {
        when(orderRepository.findAll()).thenReturn(List.of(order));

        assertThat(orderService.getAllOrders()).containsExactly(order);
        verify(orderRepository).findAll();
    }

    @Test
    void testGetOrderById() {
        when(orderRepository.findById(42L)).thenReturn(Optional.of(order));

        assertThat(orderService.getOrderById(42L)).contains(order);
        verify(orderRepository).findById(42L);
    }

    @Test
    void testUpdateOrder() {
        Order replacement = new Order(
                null,
                "Updated User",
                OrderStatus.CONFIRMED,
                new BigDecimal("150.00"),
                LocalDateTime.now());
        Order updated = new Order(
                42L,
                replacement.customerName(),
                replacement.status(),
                replacement.totalAmount(),
                replacement.createdAt());
        when(orderRepository.update(42L, replacement)).thenReturn(updated);

        assertThat(orderService.updateOrder(42L, replacement)).isEqualTo(updated);
        verify(orderRepository).update(42L, replacement);
    }
}
