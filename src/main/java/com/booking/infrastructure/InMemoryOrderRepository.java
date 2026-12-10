package com.booking.infrastructure;

import com.booking.domain.Order;
import com.booking.domain.repository.OrderRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryOrderRepository implements OrderRepository {
    private final Map<Long, Order> orders = new HashMap<>();

    @Override
    public Order save(Order order) {
        orders.put(order.getId(), order);
        return order;
    }

    @Override
    public Optional<Order> findById(Long id) {
        Order foundOrder = orders.get(id);
        return Optional.ofNullable(foundOrder);
    }
}
