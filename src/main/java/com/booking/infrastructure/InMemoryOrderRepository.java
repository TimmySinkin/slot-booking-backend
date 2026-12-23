package com.booking.infrastructure;

import com.booking.domain.Order;
import com.booking.domain.exception.ConflictException;
import com.booking.domain.repository.OrderRepository;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryOrderRepository implements OrderRepository {
    private final Map<Long, Order> orders = new HashMap<>();
    private static final AtomicLong lastId = new AtomicLong(0);

    @Override
    public Order save(Order order) {
        if (orders.containsKey(order.getId())) {
            throw new ConflictException("Заказ с id  = " + order.getId() + " уже существует");
        }
        orders.put(order.getId(), order);
        return order;
    }

    @Override
    public Optional<Order> findById(Long id) {
        Order foundOrder = orders.get(id);
        return Optional.ofNullable(foundOrder);
    }

    @Override
    public Long nextId() {
        return lastId.incrementAndGet();
    }

    @Override
    public int count() {
        return orders.size();
    }
}
