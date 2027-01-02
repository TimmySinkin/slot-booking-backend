package com.booking.config;

import com.booking.domain.repository.KitchenRepository;
import com.booking.domain.repository.TimeSlotRepository;
import com.booking.infrastructure.InMemoryDishRepository;
import org.springframework.context.ApplicationContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("dev")
class DevCatalogInitializerContextTest {
    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private InMemoryDishRepository dishRepository;

    @Autowired
    private KitchenRepository kitchenRepository;

    @Autowired
    private TimeSlotRepository timeSlotRepository;

    @Test
    void devProfile_startApplicationAndInitializesCatalog() {
        assertTrue(applicationContext.containsBean("devCatalogInitializer"));
        assertTrue(dishRepository.findById(1L).isPresent());
        assertTrue(kitchenRepository.findById(1L).isPresent());
        assertEquals(2, timeSlotRepository.findByKitchenId(1L).size());
    }
}