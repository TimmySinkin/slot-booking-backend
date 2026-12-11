package com.booking.service;

import com.booking.domain.Order;
import com.booking.domain.OrderItem;
import com.booking.domain.TimeSlot;
import com.booking.domain.exception.ConflictException;
import com.booking.domain.exception.NotFoundException;
import com.booking.domain.repository.OrderRepository;
import com.booking.domain.repository.TimeSlotRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;


public class OrderService {
    private final TimeSlotRepository timeSlotRepository;
    private final OrderRepository orderRepository;
    private final Clock clock;
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public OrderService(TimeSlotRepository timeSlotRepository, OrderRepository orderRepository, Clock clock) {
        this.timeSlotRepository = timeSlotRepository;
        this.orderRepository = orderRepository;
        this.clock = clock;
    }

    public Order createOrder(Long orderId, Long clientId, Long timeSlotId, List<OrderItem> items, String comment) {
        // 1. Получаем текущее время из Clock и сразу валидируем сам заказ (ошибки 400 до 404)
        LocalDateTime now = LocalDateTime.now(clock);
        Order order = new Order(orderId, clientId, timeSlotId, items, comment, now);

        // 2. Находим слот (ошибка 404, если слота нет)
        TimeSlot slot = timeSlotRepository.findById(timeSlotId)
                .orElseThrow(() -> new NotFoundException("Слот с id=" + timeSlotId + " не найден"));

        // 3. Проверяем время слота (ошибка 409, если слот уже начался)
        if (!now.isBefore(slot.getStartTime())) {
            throw new ConflictException("Слот с id = " + timeSlotId + " уже начался или прошёл. Время начала: " +
                    slot.getStartTime().format(DATE_TIME_FORMATTER) +
                    ", текущее время: " + now.format(DATE_TIME_FORMATTER)
            );
        }

        // 4. Резервируем место в слоте (ошибка 409, если мест не хватает)
        slot.reserve(order.getTotalMainDishesCount());

        // 5. Сохраняем изменения и возвращаем заказ
        timeSlotRepository.save(slot);
        return orderRepository.save(order);
    }
}
