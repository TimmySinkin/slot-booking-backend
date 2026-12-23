package com.booking.domain;

import com.booking.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class DishTest {
    @Test
    void constructor_whenNameIsNull_throwsValidationException() {
        assertThrows(ValidationException.class, () -> new Dish(1L, null, new BigDecimal("100")));
    }
    @Test
    void constructor_whenNameIsBlank_throwsValidationException() {
        assertThrows(ValidationException.class, () -> new Dish(1L, "  ", new BigDecimal("100")));
    }
    @Test
    void constructor_whenPriceIsNull_throwsValidationException() {
        assertThrows(ValidationException.class, () -> new Dish(1L, "Пицца", null));
    }
    @Test
    void constructor_whenPriceIsNegative_throwsValidationException() {
        assertThrows(ValidationException.class, () -> new Dish(1L, "Пицца", new BigDecimal("-1.00")));
    }
    @Test
    void constructor_whenPriceIsZero_createsDish() {
        Dish dish = new Dish(1L, "Пицца", new BigDecimal("500"));

        assertEquals(1L, dish.getId());
        assertEquals("Пицца", dish.getName());
        assertEquals(0, new BigDecimal("500").compareTo(dish.getPrice()));
    }
    @Test
    void constructor_whenIdIsNull_throwsValidationException() {
        assertThrows(ValidationException.class, () -> new Dish(null, "Пицца", new BigDecimal("100")));
    }
}
