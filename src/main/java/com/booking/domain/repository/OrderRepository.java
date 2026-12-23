package com.booking.domain.repository;

import com.booking.domain.Order;

import java.util.Optional;

public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(Long id);
    Long nextId();
    int count();
}
