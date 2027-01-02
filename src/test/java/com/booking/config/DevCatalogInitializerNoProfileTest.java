package com.booking.config;

import com.booking.infrastructure.InMemoryDishRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class DevCatalogInitializerNoProfileTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private InMemoryDishRepository dishRepository;

    @Test
    void withoutDevProfile_initializerDoesNotRun() {
        assertFalse(applicationContext.containsBean("devCatalogInitializer"));
        assertTrue(dishRepository.findById(1L).isEmpty());
    }
}
