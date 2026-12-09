package com.formation.demo.order.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Order(
        Long id,
        String customerName,
        OrderStatus status,
        BigDecimal totalAmount,
        LocalDateTime createdAt) {
}