package com.formation.demo.order.controllers.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.formation.demo.order.service.Order;
import com.formation.demo.order.service.OrderStatus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class OrderRepositoryTest {
    @Test
    void testDeleteById() {
        final OrderRepository orderRepository = new OrderRepository();
        assertThat(orderRepository.findById(1L)).isPresent();
        orderRepository.deleteById(1L);
        assertThat(orderRepository.findById(1L)).isEmpty();
    }

    @Test
    void testFindAll() {
        final OrderRepository orderRepository = new OrderRepository();
        assertThat(orderRepository.findAll()).hasSize(3);
        assertThat(orderRepository.findAll())
                .extracting(Order::customerName)
                .contains("Jean Dupont");
    }

    @Test
    void testFindById() {
        final OrderRepository orderRepository = new OrderRepository();
        assertThat(orderRepository.findById(1L))
                .get()
                .extracting(Order::customerName)
                .isEqualTo("Jean Dupont");
    }

    @Test
    void testSave() {
        final OrderRepository orderRepository = new OrderRepository();
        final Order order = new Order(null, "Eric Baldwin", OrderStatus.CONFIRMED,
                new BigDecimal("195.00"), LocalDateTime.now());
        Order saved = orderRepository.save(order);

        assertThat(saved.id()).isNotNull();
        assertThat(orderRepository.findById(saved.id())).contains(saved);
    }

    @Test
    void testUpdate() {
        final OrderRepository orderRepository = new OrderRepository();
        Order replacement = new Order(
                null, "Jean Modifie", OrderStatus.CONFIRMED,
                new BigDecimal("199.99"), LocalDateTime.now());

        Order updated = orderRepository.update(1L, replacement);

        assertThat(updated.id()).isEqualTo(1L);
        assertThat(updated.customerName()).isEqualTo("Jean Modifie");
        assertThat(updated.status()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(updated.totalAmount()).isEqualByComparingTo("199.99");
    }

    @Test
    void testUpdateRejectsUnknownId() {
        final OrderRepository orderRepository = new OrderRepository();
        Order replacement = new Order(
                null, "Inconnu", OrderStatus.PENDING,
                BigDecimal.TEN, LocalDateTime.now());

        assertThatThrownBy(() -> orderRepository.update(999L, replacement))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Order with id 999 does not exist.");
    }
}
