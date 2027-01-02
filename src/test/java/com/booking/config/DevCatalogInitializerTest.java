package com.booking.config;

import com.booking.domain.Dish;
import com.booking.domain.Kitchen;
import com.booking.domain.TimeSlot;
import com.booking.infrastructure.InMemoryDishRepository;
import com.booking.infrastructure.InMemoryKitchenRepository;
import com.booking.infrastructure.InMemoryTimeSlotRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DevCatalogInitializerTest {

    @Test
    void run_savesDishKitchenAndTimeSlots() {
        Clock clock = Clock.fixed(
                Instant.parse("2026-12-01T10:00:00Z"),
                ZoneId.of("UTC")
        );

        InMemoryDishRepository dishRepository = new InMemoryDishRepository();
        InMemoryKitchenRepository kitchenRepository = new InMemoryKitchenRepository();
        InMemoryTimeSlotRepository timeSlotRepository = new InMemoryTimeSlotRepository();
        DevCatalogInitializer initializer = new DevCatalogInitializer(
                dishRepository,
                kitchenRepository,
                timeSlotRepository,
                clock
        );

        initializer.run();

        Dish dish = dishRepository.findById(1L).orElseThrow();
        assertEquals("Шаурма классическая", dish.getName());
        assertEquals(0, new BigDecimal("250.00").compareTo(dish.getPrice()));

        Kitchen kitchen = kitchenRepository.findById(1L).orElseThrow();
        assertEquals("Шаурма №1", kitchen.getName());
        assertEquals(ZoneId.of("Asia/Tomsk"), kitchen.getTimeZone());

        List<TimeSlot> slots = timeSlotRepository.findByKitchenId(1L);
        assertEquals(2, slots.size());

        LocalDateTime expectedNow = LocalDateTime.of(2026, 12, 1, 17, 0);

        TimeSlot futureSlot = slots.stream().filter(slot -> slot.getId().equals(1L)).findFirst().orElseThrow();
        assertEquals(expectedNow.plusMinutes(30), futureSlot.getStartTime());
        assertEquals(expectedNow.plusMinutes(90), futureSlot.getEndTime());
        assertEquals(3, futureSlot.getCapacity());
        assertEquals(1L, futureSlot.getKitchenId());

        TimeSlot startedSlot = slots.stream().filter(slot -> slot.getId().equals(2L)).findFirst().orElseThrow();
        assertEquals(expectedNow.minusMinutes(10), startedSlot.getStartTime());
        assertEquals(expectedNow.plusMinutes(50), startedSlot.getEndTime());
        assertEquals(3, startedSlot.getCapacity());
        assertEquals(1L, startedSlot.getKitchenId());
    }
}

