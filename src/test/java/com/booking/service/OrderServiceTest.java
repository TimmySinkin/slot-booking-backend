package com.booking.service;

import com.booking.domain.Order;
import com.booking.domain.OrderItem;
import com.booking.domain.OrderStatus;
import com.booking.domain.TimeSlot;
import com.booking.repository.InMemoryOrderRepository;
import com.booking.repository.InMemoryTimeSlotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderServiceTest {

    private static final Long KITCHEN_ID = 1L;
    private static final Long SLOT_ID = 10L;
    private static final Long CLIENT_ID = 42L;
    private static final Long ORDER_ID = 100L;

    private static final Long CLASSIC_DISH_ID = 200L;
    private static final Long CHEESE_DISH_ID = 201L;

    private static final int SLOT_CAPACITY = 5;

    private InMemoryOrderRepository orderRepository;
    private InMemoryTimeSlotRepository timeSlotRepository;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderRepository = new InMemoryOrderRepository();
        timeSlotRepository = new InMemoryTimeSlotRepository();

        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-08T03:00:00Z"), ZoneId.of("Asia/Tomsk"));

        orderService = new OrderService(timeSlotRepository, orderRepository, fixedClock);
    }

    @Test
    void createOrder_withValidSlot_returnsAcceptedAndReservesSeats() {
        // given
        createSlot();
        List<OrderItem> items = createItems();

        // when
        orderService.createOrder(ORDER_ID, CLIENT_ID, SLOT_ID, items, "Без лука");

        // then
        TimeSlot updatedSlot = timeSlotRepository.findById(SLOT_ID).orElseThrow();

        Order savedOrder = orderRepository.findById(ORDER_ID).orElseThrow();

        assertEquals(OrderStatus.ACCEPTED, savedOrder.getStatus());
        assertEquals(SLOT_ID, savedOrder.getTimeSlotId());
        assertEquals(3, updatedSlot.getReserved());
        assertEquals(2, updatedSlot.getAvailableCapacity());
    }

    @Test
    void createOrder_withItemsAndComment_savesPriceSnapshotAndComment() {
        // given
        createSlot();
        List<OrderItem> items = createItems();

        // when
        orderService.createOrder(ORDER_ID, CLIENT_ID, SLOT_ID, items, "Без лука");

        // then
        Order savedOrder = orderRepository.findById(ORDER_ID).orElseThrow();

        assertEquals("Без лука", savedOrder.getComment());

        assertEquals(0, new BigDecimal("790.00").compareTo(savedOrder.getTotalPrice()));
        assertEquals(
                0, new BigDecimal("250.00").compareTo(savedOrder.getItems().get(0).getPriceSnapshot()));
        assertEquals(
                0, new BigDecimal("290.00").compareTo(savedOrder.getItems().get(1).getPriceSnapshot()));
    }

    private void createSlot() {
        TimeSlot slot = new TimeSlot(
                SLOT_ID,
                KITCHEN_ID,
                LocalDateTime.of(2026, 12, 8, 12, 0),
                LocalDateTime.of(2026, 12, 8, 13, 0),
                SLOT_CAPACITY
        );

        timeSlotRepository.save(slot);
    }

    private List<OrderItem> createItems() {
        return List.of(
                new OrderItem(CLASSIC_DISH_ID, "Шаурма классическая", 2, new BigDecimal("250.00")),
                new OrderItem(CHEESE_DISH_ID, "Шаурма сырная", 1, new BigDecimal("290.00")));
    }
}