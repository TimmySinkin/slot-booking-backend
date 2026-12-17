package com.booking.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class OrderTest {
    @Test
    void constructor_whenOriginalListChanges_keepsItsOwnItems() {
        // given
        OrderItem initialItem = new OrderItem(1L, "Бургер", 1, new BigDecimal("300"));
        List<OrderItem> originalItems = new ArrayList<>();
        originalItems.add(initialItem);
        LocalDateTime createdAt = LocalDateTime.of(2026,12,17,12,0);
        Order order = new Order(1L, 10L, 20L, originalItems, "Без лука", createdAt);


        // when
        originalItems.clear();

        // then
        assertEquals(1, order.getItems().size());
    }

    @Test
    void getItems_whenAddingItem_throwsUnsupportedOperationException() {
        OrderItem initialItem = new OrderItem(1L,"Бургер", 1, new BigDecimal("300"));
        Order order = new Order(1L,10L,20L,List.of(initialItem), "Без лука",
                LocalDateTime.of(2026,12,17,12,0));

        assertThrows(UnsupportedOperationException.class, () -> order.getItems().add(initialItem));
    }
}