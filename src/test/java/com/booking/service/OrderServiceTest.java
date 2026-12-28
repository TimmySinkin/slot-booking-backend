package com.booking.service;

import com.booking.domain.*;
import com.booking.domain.exception.ConflictException;
import com.booking.domain.exception.NotFoundException;
import com.booking.domain.exception.ValidationException;
import com.booking.infrastructure.InMemoryDishRepository;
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

    private static final Long CLASSIC_DISH_ID = 200L;
    private static final Long CHEESE_DISH_ID = 201L;

    private static final int SLOT_CAPACITY = 5;

    private InMemoryOrderRepository orderRepository;
    private InMemoryTimeSlotRepository timeSlotRepository;
    private InMemoryDishRepository dishRepository;
    private InMemoryKitchenRepository kitchenRepository;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderRepository = new InMemoryOrderRepository();
        timeSlotRepository = new InMemoryTimeSlotRepository();
        kitchenRepository = new InMemoryKitchenRepository();
        dishRepository = new InMemoryDishRepository();

        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-08T03:00:00Z"), ZoneId.of("Europe/Moscow"));

        kitchenRepository.save(new Kitchen(KITCHEN_ID, "Шаурма №1", ZoneId.of("Europe/Moscow")));

        // Подготавливаем каталог блюд для тестов
        dishRepository.save(new Dish(CLASSIC_DISH_ID, "Шаурма классическая", new BigDecimal("250.00")));

        dishRepository.save(new Dish(CHEESE_DISH_ID, "Шаурма сырная", new BigDecimal("290.00")));

        orderService = new OrderService(kitchenRepository, timeSlotRepository, orderRepository, dishRepository, fixedClock);
    }

    @Test
    void createOrder_whenTotalQuantityOverflowsInt_throwsConflictExceptionAndDoesNotSaveOrder() {
        // given
        createSlot();
        List<OrderItemInput> items = List.of(new OrderItemInput(CLASSIC_DISH_ID, Integer.MAX_VALUE),
                new OrderItemInput(CLASSIC_DISH_ID, Integer.MAX_VALUE), new OrderItemInput(CLASSIC_DISH_ID, 3));

        // when + then
        assertThrows(ConflictException.class, () -> orderService.createOrder(CLIENT_ID, SLOT_ID, items, null));
        assertSlotAndOrderUnchanged();
    }

    @Test
    void createOrder_whenDishUnknownAndQuantityZero_throwsValidationExceptionBeforeNotFound() {
        // given
        createSlot();
        OrderItemInput input = new OrderItemInput(999L,0);

        // when + then
        assertThrows(ValidationException.class, () -> orderService.createOrder(CLIENT_ID, SLOT_ID,
                List.of(input), "Без лука"));
    }

    @Test
    void createOrder_whenDishUnknown_throwsNotFoundExceptionAndDoesNotSaveOrder() {
        // given
        createSlot();
        OrderItemInput input = new OrderItemInput(999L,1);

        // when + then
        assertThrows(NotFoundException.class, () -> orderService.createOrder(CLIENT_ID, SLOT_ID, List.of(input),"Без лука"));

        TimeSlot unchangedSlot = timeSlotRepository.findById(SLOT_ID).orElseThrow();
        assertEquals(0, unchangedSlot.getReserved());
    }

    @Test
    void createOrder_withValidSlot_returnsAcceptedAndReservesSeats() {
        // given
        createSlot();
        List<OrderItemInput> items = createItems();

        // when
        Order order = orderService.createOrder(CLIENT_ID, SLOT_ID, items, "Без лука");

        // then
        TimeSlot updatedSlot = timeSlotRepository.findById(SLOT_ID).orElseThrow();
        Order savedOrder = orderRepository.findById(order.getId()).orElseThrow();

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
        List<OrderItemInput> items = createItems();

        // when
        Order order = orderService.createOrder(CLIENT_ID, SLOT_ID, items, "Без лука");

        // then
        Order savedOrder = orderRepository.findById(order.getId()).orElseThrow();

        assertEquals("Без лука", savedOrder.getComment());
        assertEquals(0, new BigDecimal("790.00").compareTo(savedOrder.getTotalPrice()));
        assertEquals(0, new BigDecimal("250.00").compareTo(savedOrder.getItems().get(0).priceSnapshot()));
        assertEquals(0, new BigDecimal("290.00").compareTo(savedOrder.getItems().get(1).priceSnapshot()));
    }

    @Test
    void createOrder_withCommentOf200Chars_savesOrder() {
        // given
        createSlot();
        List<OrderItemInput> items = createItems();
        String maxComment = "a".repeat(200);

        // when
        Order order = orderService.createOrder(CLIENT_ID, SLOT_ID, items, maxComment);

        // then
        Order savedOrder = orderRepository.findById(order.getId()).orElseThrow();
        assertEquals(maxComment, savedOrder.getComment());
    }

    @Test
    void createOrder_whenOrderTakesExactRemainingCapacity_succeeds() {
        // given
        createSlot();
        List<OrderItemInput> exactCapacityItems = List.of(new OrderItemInput(CLASSIC_DISH_ID, SLOT_CAPACITY));

        // when
        orderService.createOrder(CLIENT_ID, SLOT_ID, exactCapacityItems, null);

        // then
        TimeSlot updatedSlot = timeSlotRepository.findById(SLOT_ID).orElseThrow();
        assertEquals(SLOT_CAPACITY, updatedSlot.getReserved());
        assertEquals(0, updatedSlot.getAvailableCapacity());
    }

    @Test
    void createOrder_whenItemsEmptyAndSlotNotFound_throwsValidationExceptionBeforeNotFoundException() {
        // given
        List<OrderItemInput> emptyItems = List.of();

        // when + then
        assertThrows(ValidationException.class,
                () -> orderService.createOrder(CLIENT_ID, SLOT_ID, emptyItems, "Без лука"));

        assertTrue(timeSlotRepository.findById(SLOT_ID).isEmpty());
        assertEquals(0, orderRepository.count());
    }

    @Test
    void createOrder_whenItemQuantityIsZero_throwsValidationExceptionAndDoesNotSaveOrder() {
        // given
        createSlot();

        // when + then
        assertThrows(ValidationException.class,
                () -> orderService.createOrder(CLIENT_ID, SLOT_ID,
                List.of(new OrderItemInput(CLASSIC_DISH_ID, 0)), "Без лука"));

        assertSlotAndOrderUnchanged();
    }

    @Test
    void createOrder_whenCommentTooLong_throwsValidationExceptionAndDoesNotSaveOrder() {
        // given
        createSlot();
        List<OrderItemInput> items = createItems();
        String longComment = "a".repeat(201);

        // when + then
        assertThrows(ValidationException.class,
                () -> orderService.createOrder(CLIENT_ID, SLOT_ID, items, longComment));

        assertSlotAndOrderUnchanged();
    }

    @Test
    void createOrder_whenSlotNotFound_throwsNotFoundExceptionAndDoesNotSaveOrder() {
        // given
        List<OrderItemInput> items = createItems();

        // when + then
        assertThrows(NotFoundException.class,
                () -> orderService.createOrder(CLIENT_ID, SLOT_ID, items, "Без лука"));

        assertEquals(0, orderRepository.count());
    }

    @Test
    void createOrder_whenKitchenNotFound_throwsNotFoundExceptionAndDoesNotSaveOrder() {
        // given
        createSlot();
        InMemoryKitchenRepository emptyKitchenRepository = new InMemoryKitchenRepository();
        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-08T03:00:00Z"), ZoneId.of("Europe/Moscow"));
        OrderService serviceWithoutKitchen = new OrderService(emptyKitchenRepository,
                timeSlotRepository, orderRepository, dishRepository, fixedClock
        );
        List<OrderItemInput> items = createItems();

        // when + then
        assertThrows(NotFoundException.class,
                () -> serviceWithoutKitchen.createOrder(CLIENT_ID, SLOT_ID, items, "Без лука"));

        assertSlotAndOrderUnchanged();
    }

    @Test
    void createOrder_whenSlotCapacityExceeded_throwsConflictExceptionAndDoesNotSaveOrder() {
        // given
        createSlot();
        List<OrderItemInput> tooManyItems = List.of(new OrderItemInput(CLASSIC_DISH_ID,6));

        // when + then
        assertThrows(ConflictException.class,
                () -> orderService.createOrder(CLIENT_ID, SLOT_ID, tooManyItems, "Без лука")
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
        List<OrderItemInput> items = createItems();

        // when + then
        assertThrows(ConflictException.class,
                () -> orderService.createOrder(CLIENT_ID, SLOT_ID, items, "Без лука"));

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
                dishRepository, tomskClock);

        // when
        Order order = moscowOrderService.createOrder(CLIENT_ID, SLOT_ID, createItems(), null);

        // then
        Order savedOrder = orderRepository.findById(order.getId()).orElseThrow();
        TimeSlot updatedSlot = timeSlotRepository.findById(SLOT_ID).orElseThrow();

        assertEquals(OrderStatus.ACCEPTED, savedOrder.getStatus());
        assertEquals(SLOT_ID, savedOrder.getTimeSlotId());
        assertEquals(3, updatedSlot.getReserved());
        assertEquals(2, updatedSlot.getAvailableCapacity());
    }

    @Test
    void createOrder_whenValidInput_createsOrderWithDishDataFromCatalog() {
        // given
        createSlot();

        Long dishId = 202L;
        Dish dish = new Dish(dishId, "Пицца", new BigDecimal("500.00"));
        dishRepository.save(dish);
        OrderItemInput input = new OrderItemInput(dishId, 2);

        // when
        Order order = orderService.createOrder(CLIENT_ID, SLOT_ID, List.of(input), "Без лука");

        // then
        assertNotNull(order.getId());
        assertEquals(SLOT_ID, order.getTimeSlotId());
        assertEquals(CLIENT_ID, order.getClientId());
        assertEquals(1, order.getItems().size());

        OrderItem item = order.getItems().get(0);
        assertEquals(dishId, item.dishId());
        assertEquals("Пицца", item.dishName());
        assertEquals(2, item.quantity());
        assertEquals(0, new BigDecimal("500.00").compareTo(item.priceSnapshot()));
        assertEquals(0, new BigDecimal("1000.00").compareTo(item.getTotalPrice()));
    }

    @Test
    void getOrder_whenOrderExists_returnsSameOrder() {
        // given
        createSlot();
        Order firstOrder = orderService.createOrder(CLIENT_ID, SLOT_ID,
                List.of(new OrderItemInput(CLASSIC_DISH_ID, 1)), "Первый заказ");
        Order secondOrder = orderService.createOrder(CLIENT_ID, SLOT_ID,
                List.of(new OrderItemInput(CLASSIC_DISH_ID, 2)), "Второй заказ");

        // when
        Order foundOrder = orderService.getOrder(secondOrder.getId());

        // then
        assertNotNull(foundOrder);
        assertEquals(secondOrder.getId(), foundOrder.getId());
        assertEquals(secondOrder.getTimeSlotId(), foundOrder.getTimeSlotId());
        assertEquals(1, foundOrder.getItems().size());
        assertEquals(secondOrder.getItems().get(0).dishId(), foundOrder.getItems().get(0).dishId());
        assertEquals(secondOrder.getItems().get(0).quantity(), foundOrder.getItems().get(0).quantity());
        assertEquals(secondOrder.getComment(), foundOrder.getComment());
    }

    @Test
    void getOrder_whenOrderDoesNotExists_throwsNotFoundException() {
        // given
        Long unknownId = 99999999999L;

        // when
        NotFoundException exception = assertThrows(NotFoundException.class, () -> orderService.getOrder(unknownId));

        // then
        assertTrue(exception.getMessage().contains(unknownId.toString()));
    }

    private void assertSlotAndOrderUnchanged() {
        TimeSlot unchangedSlot = timeSlotRepository.findById(SLOT_ID).orElseThrow();
        assertEquals(0, unchangedSlot.getReserved());
        assertEquals(0, orderRepository.count());
    }

    private void createSlot() {
        TimeSlot slot = new TimeSlot(SLOT_ID, KITCHEN_ID,
                LocalDateTime.of(2026, 12, 8, 12, 0),
                LocalDateTime.of(2026, 12, 8, 13, 0),
                SLOT_CAPACITY);
        timeSlotRepository.save(slot);
    }

    private List<OrderItemInput> createItems() {
        return List.of(
                new OrderItemInput(CLASSIC_DISH_ID,2),
                new OrderItemInput(CHEESE_DISH_ID,1));
    }
}