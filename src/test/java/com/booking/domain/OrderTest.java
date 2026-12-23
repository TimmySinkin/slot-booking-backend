package com.booking.domain;

import com.booking.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class OrderTest {
    private static final Instant CREATED_AT = Instant.parse("2026-12-08T00:00:00.00Z");

    @Test
    void constructor_whenOriginalListChanges_keepsItsOwnItems() {
        // given
        OrderItem initialItem = new OrderItem(1L, "Бургер", 1, new BigDecimal("300"));
        List<OrderItem> originalItems = new ArrayList<>();
        originalItems.add(initialItem);
        Order order = new Order(1L, 10L, 20L, originalItems, "Без лука", CREATED_AT);

        // when
        originalItems.clear();

        // then
        assertEquals(1, order.getItems().size());
    }

    @Test
    void constructor_whenItemsIsEmpty_throwsValidationException() {
        // given
        List<OrderItem> items = List.of();

        // when / then
        assertThrows(ValidationException.class, () -> new Order(1L, 10L, 20L,
                items, "Без лука", CREATED_AT));
    }

    @Test
    void constructor_whenCommentExceeds200Characters_throwsValidationException() {
        // given
        OrderItem item = new OrderItem(1L, "Бургер", 1, new BigDecimal("300"));
        String comment = "a".repeat(201);

        // when /then
        assertThrows(ValidationException.class, () -> new Order(1L, 10L, 20L, List.of(item),
                comment, CREATED_AT));
    }

    @Test
    void constructor_whenCreatedAtIsNull_throwsValidationException() {
        // given
        OrderItem item = new OrderItem(1L, "Бургер", 1, new BigDecimal("300"));

        // when / then
        assertThrows(ValidationException.class, () -> new Order(1L, 10L, 20L, List.of(item),
                "Без лука", null));
    }

    @Test
    void constructor_whenIdIsNull_throwsValidationException() {
        // given
        OrderItem item = new OrderItem(1L, "Бургер", 1, new BigDecimal("300"));

        // when / then
        assertThrows(ValidationException.class, () -> new Order(null, 10L, 20L,
                List.of(item), "Без лука", CREATED_AT));
    }

    @Test
    void constructor_whenClientIdIsNull_throwsValidationException() {
        // given
        OrderItem item = new OrderItem(1L, "Бургер", 1, new BigDecimal("300"));

        // when / then
        assertThrows(ValidationException.class,
                () -> new Order(1L, null, 20L, List.of(item), "Без лука", CREATED_AT));
    }

    @Test
    void constructor_whenTimeSlotIdIsNull_throwsValidationException() {
        // given
        OrderItem item = new OrderItem(1L, "Бургер", 1, new BigDecimal("300"));

        // when / then
        assertThrows(ValidationException.class,
                () -> new Order(1L, 10L, null, List.of(item), "Без лука", CREATED_AT));
    }

    @Test
    void getItems_whenAddingItem_throwsUnsupportedOperationException() {
        OrderItem initialItem = new OrderItem(1L, "Бургер", 1,
                new BigDecimal("300"));
        Order order = new Order(1L, 10L,
                20L, List.of(initialItem), "Без лука", CREATED_AT);

        assertThrows(UnsupportedOperationException.class, () -> order.getItems().add(initialItem));
    }

    @Test
    void getTotalPrice_calculatesTotalPriceForAllItems() {
        // given
        List<OrderItem> items = List.of(
                new OrderItem(1L, "Бургер", 2, new BigDecimal("300")),
                new OrderItem(2L, "Картофель", 3, new BigDecimal("100"))
        );
        Order order = new Order(1L, 10L, 20L, items, null, CREATED_AT);

        // when
        BigDecimal totalPrice = order.getTotalPrice();

        // then
        assertEquals(0, new BigDecimal("900").compareTo(totalPrice));
    }

    @Test
    void getTotalMainDishesCount_calculatesTotalQuantity() {
        // given
        List<OrderItem> items = List.of(
                new OrderItem(1L, "Бургер", Integer.MAX_VALUE, new BigDecimal("300")),
                new OrderItem(2L, "Картофель", Integer.MAX_VALUE, new BigDecimal("100")),
                new OrderItem(3L, "Напиток", 3, new BigDecimal("200"))
        );
        Order order = new Order(1L, 10L, 20L, items, null, CREATED_AT);

        // when
        long totalCount = order.getTotalMainDishesCount();

        // then
        assertEquals(4294967297L, totalCount);
    }
}