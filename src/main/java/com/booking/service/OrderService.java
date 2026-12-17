package com.booking.service;

import com.booking.domain.Kitchen;
import com.booking.domain.Order;
import com.booking.domain.OrderItem;
import com.booking.domain.TimeSlot;
import com.booking.domain.exception.ConflictException;
import com.booking.domain.exception.NotFoundException;
import com.booking.domain.repository.KitchenRepository;
import com.booking.domain.repository.OrderRepository;
import com.booking.domain.repository.TimeSlotRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;


public class OrderService {
    private final KitchenRepository kitchenRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final OrderRepository orderRepository;
    private final Clock clock;
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public OrderService(KitchenRepository kitchenRepository, TimeSlotRepository timeSlotRepository, OrderRepository orderRepository, Clock clock) {
        this.kitchenRepository = kitchenRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.orderRepository = orderRepository;
        this.clock = clock;
    }

    public Order createOrder(Long orderId, Long clientId, Long timeSlotId, List<OrderItem> items, String comment) {
        // 1. Получаем текущее время из Clock и сразу валидируем сам заказ (ошибки 400 до 404)
        Instant now = Instant.now(clock);

        Order order = new Order(orderId, clientId, timeSlotId, items, comment, now);

        // 2. Находим слот (ошибка 404, если слота нет)
        TimeSlot slot = timeSlotRepository.findById(timeSlotId)
                .orElseThrow(() -> new NotFoundException("Слот с id=" + timeSlotId + " не найден"));

        // 3.Находим кухню
        Kitchen kitchen = kitchenRepository.findById(slot.getKitchenId())
                .orElseThrow(() -> new NotFoundException("Кухня с id = " + slot.getKitchenId() + " не найдена"));

        // 4. Проверяем время слота (ошибка 409, если слот уже начался)
        if (slot.hasStarted(kitchen.getTimeZone(), now)) {
            throw new ConflictException("Слот с id = " + timeSlotId + " уже начался или прошёл. Время начала: " +
                    slot.getStartTime().format(DATE_TIME_FORMATTER) +
                    ", текущее время: " + now.atZone(kitchen.getTimeZone()).format(DATE_TIME_FORMATTER)
            );
        }

        // 5. Резервируем место в слоте (ошибка 409, если мест не хватает)
        slot.reserve(order.getTotalMainDishesCount());

        // 6. Сохраняем изменения и возвращаем заказ
        timeSlotRepository.save(slot);
        return orderRepository.save(order);
    }
}
