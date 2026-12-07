package com.booking.service;

import com.booking.domain.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {

    @Test
    void shouldCreateOrderAndDecreaseSlotCapacity() {
        // given: одна кухня и слот на 5 основных блюд
        Kitchen kitchen = new Kitchen(1L, "Основная кухня");
        LocalDateTime start = LocalDateTime.now().plusHours(1);
        LocalDateTime end = start.plusHours(1);
        TimeSlot slot = new TimeSlot(10L, kitchen.getId(), start, end, 5);

        List<OrderItem> items = List.of(
                new OrderItem(100L, "Шаурма классическая", 2, new BigDecimal("250.00")),
                new OrderItem(101L, "Шаурма сырная", 1, new BigDecimal("290.00"))
        );

        // when: клиент оформляет заказ из 3 основных блюд
        Order order = new Order(1000L, 42L, slot.getId(), items, "Без лука");
        slot.reserve(order.getTotalMainDishesCount());

        // then: заказ в статусе Принят, а в слоте занято 3 из 5 мест
        assertEquals(OrderStatus.ACCEPTED, order.getStatus());
        assertEquals(3, slot.getReserved());
        assertEquals(2, slot.getAvailableCapacity());
    }
}

