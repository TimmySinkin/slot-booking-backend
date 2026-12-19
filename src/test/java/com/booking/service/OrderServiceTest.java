package com.booking.service;

import com.booking.domain.Kitchen;
import com.booking.domain.Order;
import com.booking.domain.OrderItem;
import com.booking.domain.OrderStatus;
import com.booking.domain.TimeSlot;
import com.booking.domain.exception.ConflictException;
import com.booking.domain.exception.NotFoundException;
import com.booking.domain.exception.ValidationException;
import com.booking.infrastructure.InMemoryKitchenRepository;
import com.booking.infrastructure.InMemoryOrderRepository;
import com.booking.infrastructure.InMemoryTimeSlotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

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
    private InMemoryKitchenRepository kitchenRepository;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderRepository = new InMemoryOrderRepository();
        timeSlotRepository = new InMemoryTimeSlotRepository();
        kitchenRepository = new InMemoryKitchenRepository();

        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-08T03:00:00Z"), ZoneId.of("Europe/Moscow"));

        kitchenRepository.save(new Kitchen(KITCHEN_ID, "Шаурма №1", ZoneId.of("Europe/Moscow")));

        orderService = new OrderService(kitchenRepository, timeSlotRepository, orderRepository, fixedClock);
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
        assertEquals(CLIENT_ID, savedOrder.getClientId());
        assertEquals(Instant.parse("2026-12-08T03:00:00Z"), savedOrder.getCreatedAt());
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
        assertEquals(0, new BigDecimal("250.00").compareTo(savedOrder.getItems().get(0).priceSnapshot()));
        assertEquals(0, new BigDecimal("290.00").compareTo(savedOrder.getItems().get(1).priceSnapshot()));
    }

    @Test
    void createOrder_withCommentOf200Chars_savesOrder() {
        // given
        createSlot();
        List<OrderItem> items = createItems();
        String maxComment = "a".repeat(200);

        // when
        orderService.createOrder(ORDER_ID, CLIENT_ID, SLOT_ID, items, maxComment);

        // then
        Order savedOrder = orderRepository.findById(ORDER_ID).orElseThrow();
        assertEquals(maxComment, savedOrder.getComment());
    }

    @Test
    void createOrder_whenOrderTakesExactRemainingCapacity_succeeds() {
        // given
        createSlot();
        List<OrderItem> exactCapacityItems = List.of(new OrderItem(
                        CLASSIC_DISH_ID, "Шаурма классическая", SLOT_CAPACITY, new BigDecimal("250.00")));

        // when
        orderService.createOrder(ORDER_ID, CLIENT_ID, SLOT_ID, exactCapacityItems, null);

        // then
        TimeSlot updatedSlot = timeSlotRepository.findById(SLOT_ID).orElseThrow();
        assertEquals(SLOT_CAPACITY, updatedSlot.getReserved());
        assertEquals(0, updatedSlot.getAvailableCapacity());
    }

    @Test
    void createOrder_whenItemsEmptyAndSlotNotFound_throwsValidationExceptionBeforeNotFoundException() {
        // given
        List<OrderItem> emptyItems = List.of();

        // when + then
        assertThrows(ValidationException.class,
                () -> orderService.createOrder(ORDER_ID, CLIENT_ID, SLOT_ID, emptyItems, "Без лука"));

        assertTrue(timeSlotRepository.findById(SLOT_ID).isEmpty());
        assertTrue(orderRepository.findById(ORDER_ID).isEmpty());
    }

    @Test
    void createOrder_whenItemQuantityIsZero_throwsValidationExceptionAndDoesNotSaveOrder() {
        // given
        createSlot();

        // when + then
        assertThrows(ValidationException.class,
                () -> orderService.createOrder(ORDER_ID, CLIENT_ID, SLOT_ID,
                List.of(new OrderItem(CLASSIC_DISH_ID, "Шаурма классическая",
                0, new BigDecimal("250.00"))), "Без лука"));

        assertSlotAndOrderUnchanged();
    }

    @Test
    void createOrder_whenCommentTooLong_throwsValidationExceptionAndDoesNotSaveOrder() {
        // given
        createSlot();
        List<OrderItem> items = createItems();
        String longComment = "a".repeat(201);

        // when + then
        assertThrows(ValidationException.class,
                () -> orderService.createOrder(ORDER_ID, CLIENT_ID, SLOT_ID, items, longComment));

        assertSlotAndOrderUnchanged();
    }

    @Test
    void createOrder_whenSlotNotFound_throwsNotFoundExceptionAndDoesNotSaveOrder() {
        // given
        List<OrderItem> items = createItems();

        // when + then
        assertThrows(NotFoundException.class,
                () -> orderService.createOrder(ORDER_ID, CLIENT_ID, SLOT_ID, items, "Без лука"));

        assertTrue(orderRepository.findById(ORDER_ID).isEmpty());
    }

    @Test
    void createOrder_whenKitchenNotFound_throwsNotFoundExceptionAndDoesNotSaveOrder() {
        // given
        createSlot();
        InMemoryKitchenRepository emptyKitchenRepository = new InMemoryKitchenRepository();
        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-08T03:00:00Z"), ZoneId.of("Europe/Moscow"));
        OrderService serviceWithoutKitchen = new OrderService(emptyKitchenRepository,
                timeSlotRepository, orderRepository, fixedClock
        );
        List<OrderItem> items = createItems();

        // when + then
        assertThrows(NotFoundException.class,
                () -> serviceWithoutKitchen.createOrder(ORDER_ID, CLIENT_ID, SLOT_ID, items, "Без лука"));

        assertSlotAndOrderUnchanged();
    }

    @Test
    void createOrder_whenSlotCapacityExceeded_throwsConflictExceptionAndDoesNotSaveOrder() {
        // given
        createSlot();
        List<OrderItem> tooManyItems = List.of(new OrderItem(CLASSIC_DISH_ID, "Шаурма классическая", 6,
                        new BigDecimal("250.00"))
        );

        // when + then
        assertThrows(ConflictException.class,
                () -> orderService.createOrder(ORDER_ID, CLIENT_ID, SLOT_ID, tooManyItems, "Без лука")
        );

        assertSlotAndOrderUnchanged();
    }

    @Test
    void createOrder_whenSlotStartTimeEqualsNow_throwsConflictExceptionAndDoesNotSaveOrder() {
        // given
        TimeSlot startedSlot = new TimeSlot(SLOT_ID, KITCHEN_ID,
                LocalDateTime.of(2026, 12, 8, 6, 0),
                LocalDateTime.of(2026, 12, 8, 7, 0),
                SLOT_CAPACITY);
        timeSlotRepository.save(startedSlot);
        List<OrderItem> items = createItems();

        // when + then
        assertThrows(ConflictException.class,
                () -> orderService.createOrder(ORDER_ID, CLIENT_ID, SLOT_ID, items, "Без лука"));

        assertSlotAndOrderUnchanged();
    }

    @Test
    void createOrder_whenKitchenInMoscowAndSlotNotStartedYet_succeeds() {
        // given
        Long moscowKitchenId = 2L;

        kitchenRepository.save(new Kitchen(moscowKitchenId, "Шаурма МСК", ZoneId.of("Europe/Moscow")));

        TimeSlot moscowSlot = new TimeSlot(SLOT_ID, moscowKitchenId,
                LocalDateTime.of(2026, 12, 8, 10, 0),
                LocalDateTime.of(2026, 12, 8, 11, 0), SLOT_CAPACITY);
        timeSlotRepository.save(moscowSlot);

        // Часы в зоне Asia/Tomsk (12:00), но кухня в Europe/Moscow (8:00) - зона часов не должна влиять
        Clock tomskClock = Clock.fixed(Instant.parse("2026-12-08T05:00:00Z"), ZoneId.of("Asia/Tomsk"));

        OrderService moscowOrderService = new OrderService(kitchenRepository, timeSlotRepository, orderRepository,
                tomskClock);

        // when
        moscowOrderService.createOrder(ORDER_ID, CLIENT_ID, SLOT_ID, createItems(), null);

        // then
        Order savedOrder = orderRepository.findById(ORDER_ID).orElseThrow();
        TimeSlot updatedSlot = timeSlotRepository.findById(SLOT_ID).orElseThrow();

        assertEquals(OrderStatus.ACCEPTED, savedOrder.getStatus());
        assertEquals(SLOT_ID, savedOrder.getTimeSlotId());
        assertEquals(3, updatedSlot.getReserved());
        assertEquals(2, updatedSlot.getAvailableCapacity());
    }

    private void assertSlotAndOrderUnchanged() {
        TimeSlot unchangedSlot = timeSlotRepository.findById(SLOT_ID).orElseThrow();
        assertEquals(0, unchangedSlot.getReserved());
        assertTrue(orderRepository.findById(ORDER_ID).isEmpty());
    }

    private void createSlot() {
        TimeSlot slot = new TimeSlot(SLOT_ID, KITCHEN_ID,
                LocalDateTime.of(2026, 12, 8, 12, 0),
                LocalDateTime.of(2026, 12, 8, 13, 0),
                SLOT_CAPACITY);
        timeSlotRepository.save(slot);
    }

    private List<OrderItem> createItems() {
        return List.of(
                new OrderItem(CLASSIC_DISH_ID, "Шаурма классическая", 2, new BigDecimal("250.00")),
                new OrderItem(CHEESE_DISH_ID, "Шаурма сырная", 1, new BigDecimal("290.00")));
    }
}