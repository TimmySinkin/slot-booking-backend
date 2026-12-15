package com.booking.service;

import com.booking.domain.Kitchen;
import com.booking.domain.TimeSlot;
import com.booking.domain.exception.NotFoundException;
import com.booking.domain.exception.ValidationException;
import com.booking.infrastructure.InMemoryKitchenRepository;
import com.booking.infrastructure.InMemoryTimeSlotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TimeSlotServiceTest {

    private static final Long KITCHEN_ID = 1L;
    private static final ZoneId TOMSK_ZONE = ZoneId.of("Asia/Tomsk");
    private static final LocalDate DATE = LocalDate.of(2026, 12, 15);
    private static final LocalDateTime NOW = DATE.atTime(8, 0);

    private InMemoryKitchenRepository kitchenRepository;
    private InMemoryTimeSlotRepository timeSlotRepository;
    private TimeSlotService timeSlotService;

    @BeforeEach
    void setUp() {
        kitchenRepository = new InMemoryKitchenRepository();
        timeSlotRepository = new InMemoryTimeSlotRepository();

        Clock fixedClock = Clock.fixed(NOW.atZone(TOMSK_ZONE).toInstant(), TOMSK_ZONE);

        timeSlotService = new TimeSlotService(kitchenRepository, timeSlotRepository, fixedClock);
    }

    @Test
    void findAvailableSlots_withMixedSlots_returnsOnlyAvailableSortedByStartTime() {
        // given
        kitchenRepository.save(new Kitchen(KITCHEN_ID, "Шаурма №1", TOMSK_ZONE)
        );

        TimeSlot slot3 = new TimeSlot(3L, KITCHEN_ID,
                LocalDateTime.of(2026, 12, 15, 14, 0),
                LocalDateTime.of(2026, 12, 15, 15, 0),
                5
        );
        slot3.reserve(5);
        timeSlotRepository.save(slot3);

        TimeSlot slot1 = new TimeSlot(1L, KITCHEN_ID,
                LocalDateTime.of(2026, 12, 15, 10, 0),
                LocalDateTime.of(2026, 12, 15, 11, 0),
                5
        );
        slot1.reserve(2);
        timeSlotRepository.save(slot1);

        TimeSlot slot2 = new TimeSlot(2L, KITCHEN_ID,
                LocalDateTime.of(2026, 12, 15, 12, 0),
                LocalDateTime.of(2026, 12, 15, 13, 0),
                5
        );
        timeSlotRepository.save(slot2);

        // when
        List<AvailableSlotView> result = timeSlotService.findAvailableSlots(KITCHEN_ID, DATE);

        // then
        assertEquals(2, result.size());

        assertEquals(1L, result.get(0).id());
        assertEquals(2L, result.get(1).id());

        assertEquals(3, result.get(0).availableCapacity());
        assertEquals(5, result.get(1).availableCapacity());

        assertEquals(OffsetDateTime.of(2026, 12, 15, 10, 0, 0,
                0, ZoneOffset.ofHours(7)), result.get(0).startTime());

        assertEquals(OffsetDateTime.of(2026, 12, 15, 11, 0, 0,
                0, ZoneOffset.ofHours(7)), result.get(0).endTime());

        assertEquals(OffsetDateTime.of(2026, 12, 15, 12, 0, 0,
                0, ZoneOffset.ofHours(7)), result.get(1).startTime());

        assertEquals(OffsetDateTime.of(2026, 12, 15, 13, 0, 0,
                0, ZoneOffset.ofHours(7)), result.get(1).endTime());
    }

    @Test
    void findAvailableSlots_whenNoSlotsForDate_returnsEmptyList() {
        // given
        kitchenRepository.save(new Kitchen(KITCHEN_ID, "Шаурма №1", TOMSK_ZONE));

        TimeSlot slotOnAnotherDay = new TimeSlot(1L, KITCHEN_ID, DATE.plusDays(1)
                .atTime(10, 0), DATE.plusDays(1).atTime(11, 0), 5);
        timeSlotRepository.save(slotOnAnotherDay);

        // when
        List<AvailableSlotView> result = timeSlotService.findAvailableSlots(KITCHEN_ID, DATE);

        // then
        assertTrue(result.isEmpty());
    }

    @Test
    void findAvailableSlots_ignoresSlotsFromOtherKitchens() {
        //given
        Long otherKitchenId = 2L;

        kitchenRepository.save(new Kitchen(KITCHEN_ID, "Шаурма №1", TOMSK_ZONE));
        kitchenRepository.save(new Kitchen(otherKitchenId, "Шаурма №2", TOMSK_ZONE));

        // Свободный слот первой кухни
        TimeSlot firstKitchenSlot = new TimeSlot(1L, KITCHEN_ID,
                LocalDateTime.of(2026, 12, 15, 10, 0),
                LocalDateTime.of(2026, 12, 15, 11, 0), 5);
        timeSlotRepository.save(firstKitchenSlot);

        // Свободный слот второй кухни
        TimeSlot otherKitchenSlot = new TimeSlot(2L, otherKitchenId,
                LocalDateTime.of(2026, 12, 15, 12, 0),
                LocalDateTime.of(2026, 12, 15, 13, 0), 5);
        timeSlotRepository.save(otherKitchenSlot);


        // when
        List<AvailableSlotView> result = timeSlotService.findAvailableSlots(KITCHEN_ID, DATE);

        // then
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).id());
    }

    @Test
    void findAvailableSlots_whenKitchenIdOrDateIsNull_throwsValidationException() {
        // when & then
        assertThrows(ValidationException.class, () -> timeSlotService.findAvailableSlots(null, DATE));

        assertThrows(ValidationException.class, () -> timeSlotService.findAvailableSlots(KITCHEN_ID, null));
    }

    @Test
    void findAvailableSlots_whenKitchenNotFound_throwsNotFoundException() {
        // when & then
        assertThrows(NotFoundException.class, () -> timeSlotService.findAvailableSlots(999L, DATE));
    }

    @Test
    void findAvailableSlots_ignoresSlotsThatHaveAlreadyStartedOrStartNow() {
        // сейчас = 08:00 по Томску (см. setUp)

        // given
        kitchenRepository.save(
                new Kitchen(KITCHEN_ID, "Шаурма №1", TOMSK_ZONE)
        );

        saveSlot(1L, DATE.atTime(7, 0), DATE.atTime(9, 0));
        saveSlot(2L, DATE.atTime(8, 0), DATE.atTime(9, 0));
        saveSlot(3L, DATE.atTime(10, 0), DATE.atTime(11, 0));

        // when
        List<AvailableSlotView> result =
                timeSlotService.findAvailableSlots(KITCHEN_ID, DATE);

        // then
        assertEquals(1, result.size());
        assertEquals(3L, result.get(0).id());
    }

    private void saveSlot(Long id, LocalDateTime start, LocalDateTime end) {
        timeSlotRepository.save(
                new TimeSlot(id, KITCHEN_ID, start, end, 5)
        );
    }
}