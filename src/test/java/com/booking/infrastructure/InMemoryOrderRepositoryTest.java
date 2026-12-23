package com.booking.infrastructure;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryOrderRepositoryTest {
    @Test
    void nextId_whenCalledTwice_returnsDifferentIncreasingIds() {
        // given
        InMemoryOrderRepository repository = new InMemoryOrderRepository();

        // when
        Long first = repository.nextId();
        Long second = repository.nextId();

        // then
        assertTrue(second > first, "first=" + first + ", second=" + second);
    }

    @Test
    void count_whenRepositoryIsEmpty_returnsZero() {
        // given
        InMemoryOrderRepository repository = new InMemoryOrderRepository();

        // when
        int count = repository.count();

        // then
        assertEquals(0, count);
    }

    @Test
    void nextId_eachRepositoryStartFromOne() {
        InMemoryOrderRepository repository1 = new InMemoryOrderRepository();
        InMemoryOrderRepository repository2 = new InMemoryOrderRepository();

        assertEquals(1L, repository1.nextId());
        assertEquals(1L, repository2.nextId());
        assertEquals(2L, repository1.nextId());
        assertEquals(2L, repository2.nextId());

    }
}