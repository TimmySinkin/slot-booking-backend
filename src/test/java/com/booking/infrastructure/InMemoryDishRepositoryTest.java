package com.booking.infrastructure;

import com.booking.domain.Dish;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class InMemoryDishRepositoryTest {
    @Test
    void findById_whenDishExists_thenReturnDish() {
        // given
        InMemoryDishRepository repository = new InMemoryDishRepository();

        Dish firstDish = new Dish(1L, "Пицца", new BigDecimal("500"));
        Dish secondDish = new Dish(2L, "Паста", new BigDecimal("350"));
        repository.save(firstDish);
        repository.save(secondDish);

        // when
        Optional<Dish> result = repository.findById(2L);

        // then
        assertTrue(result.isPresent());
        assertEquals("Паста", result.get().getName());
        assertEquals(0, new BigDecimal("350").compareTo(result.get().getPrice()));
    }

    @Test
    void findById_whenNoDishExists_returnEmpty() {
        // given
        InMemoryDishRepository repository= new InMemoryDishRepository();

        // when
        Optional<Dish> result = repository.findById(999L);

        // then
        assertTrue(result.isEmpty());
    }
}
