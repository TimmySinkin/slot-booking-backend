package com.booking.service;

import com.booking.domain.Order;
import com.booking.domain.OrderItem;
import com.booking.domain.TimeSlot;
import com.booking.repository.OrderRepository;
import com.booking.repository.TimeSlotRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;


public class OrderService {
    private final TimeSlotRepository timeSlotRepository;
    private final OrderRepository orderRepository;
    private final Clock clock;

    public OrderService(TimeSlotRepository timeSlotRepository, OrderRepository orderRepository, Clock clock) {
        this.timeSlotRepository = timeSlotRepository;
        this.orderRepository = orderRepository;
        this.clock = clock;
    }

    public Order createOrder(Long orderId, Long clientId, Long timeSlotId, List<OrderItem> items, String comment){

        // 1. Находим слот
        TimeSlot slot = timeSlotRepository.findById(timeSlotId).orElseThrow(() -> new IllegalArgumentException("Слот не найден"));

        // 2. Проверяем время
        LocalDateTime now = LocalDateTime.now(clock);

        if (!now.isBefore(slot.getStartTime())) {
            throw new IllegalStateException("Слот уже начался или прошёл");
        }

        // 3. Создаём заказ
        Order order = new Order(orderId, clientId, timeSlotId, items, comment);

        // 4.Резервируем место
        slot.reserve(order.getTotalMainDishesCount());

        // 5. Сохраняем изменения
        timeSlotRepository.save(slot);

        // 6. Сохраняем и возвращаем заказ
        return orderRepository.save(order);
    }
}
