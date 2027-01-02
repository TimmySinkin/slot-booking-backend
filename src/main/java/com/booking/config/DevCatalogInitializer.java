package com.booking.config;

import com.booking.domain.Dish;
import com.booking.domain.Kitchen;
import com.booking.domain.TimeSlot;
import com.booking.domain.repository.KitchenRepository;
import com.booking.domain.repository.TimeSlotRepository;
import com.booking.infrastructure.InMemoryDishRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Component
@Profile("dev")
public class DevCatalogInitializer implements CommandLineRunner {

    private final InMemoryDishRepository dishRepository;
    private final KitchenRepository kitchenRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final Clock clock;

    private static final Logger log = LoggerFactory.getLogger(DevCatalogInitializer.class);

    public DevCatalogInitializer(
            InMemoryDishRepository dishRepository,
            KitchenRepository kitchenRepository,
            TimeSlotRepository timeSlotRepository,
            Clock clock
    ) {
        this.dishRepository = dishRepository;
        this.kitchenRepository = kitchenRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.clock = clock;
    }

    @Override
    public void run(String... args) {
        Kitchen kitchen = new Kitchen(1L, "Шаурма №1", ZoneId.of("Asia/Tomsk"));
        kitchenRepository.save(kitchen);
        dishRepository.save(new Dish(1L, "Шаурма классическая", new BigDecimal("250.00")));

        LocalDateTime now = LocalDateTime.now(clock.withZone(kitchen.getTimeZone()));
        TimeSlot futureSlot = new TimeSlot(1L, 1L, now.plusMinutes(30), now.plusMinutes(90), 3);

        log.info(
                "Demo catalog initialized. Use date={} for GET /api/v1/slots?kitchenId=1",
                futureSlot.getStartTime().toLocalDate());

        TimeSlot startedSlot = new TimeSlot(2L, 1L, now.minusMinutes(10), now.plusMinutes(50), 3);
        timeSlotRepository.save(futureSlot);
        timeSlotRepository.save(startedSlot);
    }
}
