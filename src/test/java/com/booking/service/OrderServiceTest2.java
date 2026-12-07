package com.booking.service;

import com.booking.domain.Order;
import com.booking.domain.OrderItem;
import com.booking.domain.OrderStatus;
import com.booking.domain.TimeSlot;
import com.booking.repository.InMemoryOrderRepository;
import com.booking.repository.InMemoryTimeSlotRepository;

import com.booking.service.OrderService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class OrderServiceTest2 {

    @Test
    void shouldCreateOrderSuccessfully() {

        // 1. Создаём репозитории
        InMemoryOrderRepository orderRepository = new InMemoryOrderRepository();
        InMemoryTimeSlotRepository timeSlotRepository = new InMemoryTimeSlotRepository();
        // 2. Фиксируем время
        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC);
        // 3. Создаём сервис
        OrderService orderService = new OrderService(timeSlotRepository, orderRepository, fixedClock);
        // 4. Создаём слот
        TimeSlot slot = new TimeSlot(10L, 1L,
                LocalDateTime.of(2026, 12, 8, 12, 0),
                LocalDateTime.of(2026, 12, 8, 13, 0), 5);
        timeSlotRepository.save(slot);
        // 5. Создаём блюда
        List<OrderItem> items = List.of(new OrderItem(100L, "Шаурма классическая", 2,
                        new BigDecimal("250.00")), new OrderItem(101L, "Шаурма сырная",
                        1, new BigDecimal("290.00")));
        // 6. Создаём заказ
        Order order = orderService.createOrder(1L, 42L, slot.getId(), items, "Без лука");
        // 7. Проверяем результат
        assertEquals(OrderStatus.ACCEPTED, order.getStatus());
        assertEquals(3, slot.getReserved());
        assertEquals(2, slot.getAvailableCapacity());
    }
}
