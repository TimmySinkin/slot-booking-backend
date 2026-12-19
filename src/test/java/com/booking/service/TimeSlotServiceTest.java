package com.booking.service;

import com.booking.domain.Kitchen;
import com.booking.domain.TimeSlot;
import com.booking.domain.exception.NotFoundException;
import com.booking.domain.exception.ValidationException;
import com.booking.infrastructure.InMemoryKitchenRepository;
import com.booking.infrastructure.InMemoryTimeSlotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Stream;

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
        kitchenRepository.save(new Kitchen(KITCHEN_ID, "Шаурма №1", TOMSK_ZONE));

        TimeSlot slot3 = new TimeSlot(3L, KITCHEN_ID,
                LocalDateTime.of(2026, 12, 15, 14, 0),
                LocalDateTime.of(2026, 12, 15, 15, 0),
                5);
        slot3.reserve(5);
        timeSlotRepository.save(slot3);

        TimeSlot slot1 = new TimeSlot(1L, KITCHEN_ID,
                LocalDateTime.of(2026, 12, 15, 12, 0),
                LocalDateTime.of(2026, 12, 15, 13, 0),
                5);
        slot1.reserve(4);
        timeSlotRepository.save(slot1);

        TimeSlot slot2 = new TimeSlot(2L, KITCHEN_ID,
                LocalDateTime.of(2026, 12, 15, 10, 0),
                LocalDateTime.of(2026, 12, 15, 11, 0),
                5);
        timeSlotRepository.save(slot2);

        // when
        List<AvailableSlotView> result = timeSlotService.findAvailableSlots(KITCHEN_ID, DATE);

        // then
        assertEquals(2, result.size());
        assertEquals(List.of(2L, 1L), result.stream().map(AvailableSlotView::id).toList());

        AvailableSlotView resultSlot1 = findSlotById(result, 1L);
        AvailableSlotView resultSlot2 = findSlotById(result, 2L);

        assertEquals(1, resultSlot1.availableCapacity());
        assertEquals(5, resultSlot2.availableCapacity());

        assertEquals(OffsetDateTime.of(2026, 12, 15, 12, 0, 0,
                0, ZoneOffset.ofHours(7)), resultSlot1.startTime());
        assertEquals(OffsetDateTime.of(2026, 12, 15, 13, 0, 0,
                0, ZoneOffset.ofHours(7)), resultSlot1.endTime());
        assertEquals(OffsetDateTime.of(2026, 12, 15, 10, 0, 0,
                0, ZoneOffset.ofHours(7)), resultSlot2.startTime());
        assertEquals(OffsetDateTime.of(2026, 12, 15, 11, 0, 0,
                0, ZoneOffset.ofHours(7)), resultSlot2.endTime());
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
        // Сейчас = 08:00 по Томску (см. setUp)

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

    @ParameterizedTest(name = "{0}")
    @MethodSource("slotCases")
    void findAvailableSlots_filtersSlotsByStartDate(String caseName, LocalDateTime startTime, LocalDateTime endTime, boolean expectedIncluded) {
        // given
        kitchenRepository.save(new Kitchen(KITCHEN_ID, "Шаурма №1", TOMSK_ZONE));
        TimeSlot slot = saveSlot(startTime, endTime);
        TimeSlotService service = createService(DATE.minusDays(1).atTime(12, 0));

        // when
        List<AvailableSlotView> result = service.findAvailableSlots(KITCHEN_ID, DATE);

        // then
        List<Long> expectedSlotIds = expectedIncluded ? List.of(slot.getId()) : List.of();

        assertEquals(expectedSlotIds, result.stream().map(AvailableSlotView::id).toList(), caseName);
    }

    private static Stream<Arguments> slotCases() {
        return Stream.of(
                Arguments.of("Слот с 00:00 до 01:00 15-го числа входит", atDay(15, 0, 0),
                        atDay(15, 1, 0), true),
                Arguments.of("Слот с 00:00 до 01:00 16-го - не входит", atDay(16, 0, 0),
                        atDay(16, 1, 0), false),
                Arguments.of("Слот через полночь с 15-го на 16-е - входит в 15-е", atDay(15, 23, 30),
                        atDay(16, 0, 30), true),
                Arguments.of("Слот через полночь с 14-го на 15-е - не входит в 15-е",
                        atDay(14, 23, 30), atDay(15, 0, 30), false)
        );
    }

    @Test
    void findAvailableSlots_whenRequestedDateIsInThePast_returnsEmptyList() {
        // given
        kitchenRepository.save(new Kitchen(KITCHEN_ID, "Шаурма №1", TOMSK_ZONE));
        saveSlot(1L, atDay(14, 10, 0), atDay(14, 11, 0));

        // when
        List<AvailableSlotView> result = timeSlotService.findAvailableSlots(KITCHEN_ID, DATE.minusDays(1));

        // then
        assertTrue(result.isEmpty());
    }

    @Test
    void findAvailableSlots_whenKitchenUsesAnotherTimeZone_returnsSlotsWithKitchenOffset() {
        // given
        ZoneId moscowZone = ZoneId.of("Europe/Moscow");
        kitchenRepository.save(new Kitchen(KITCHEN_ID, "Шаурма №1", moscowZone));
        saveSlot(1L, atDay(15, 1, 0), atDay(15, 2, 0));
        saveSlot(2L, atDay(15, 10, 0), atDay(15, 11, 0));
        saveSlot(3L, atDay(15, 22, 0), atDay(15, 23, 0));
        TimeSlotService service = createService(atDay(15, 4, 30));

        // when
        List<AvailableSlotView> result = service.findAvailableSlots(KITCHEN_ID, DATE);

        // then
        assertEquals(3, result.size());

        AvailableSlotView slot1 = findSlotById(result, 1L);
        AvailableSlotView slot2 = findSlotById(result, 2L);
        AvailableSlotView slot3 = findSlotById(result, 3L);

        assertAll(
                () -> assertEquals(OffsetDateTime.parse("2026-12-15T01:00:00+03:00"),
                        slot1.startTime()),
                () -> assertEquals(OffsetDateTime.parse("2026-12-15T02:00:00+03:00"),
                        slot1.endTime()),
                () -> assertEquals(OffsetDateTime.parse("2026-12-15T10:00:00+03:00"),
                        slot2.startTime()),
                () -> assertEquals(OffsetDateTime.parse("2026-12-15T11:00:00+03:00"),
                        slot2.endTime()),
                () -> assertEquals(OffsetDateTime.parse("2026-12-15T22:00:00+03:00"),
                        slot3.startTime()),
                () -> assertEquals(OffsetDateTime.parse("2026-12-15T23:00:00+03:00"),
                        slot3.endTime()));
    }

    private AvailableSlotView findSlotById(List<AvailableSlotView> slots, Long id) {
        return slots.stream().filter(slot -> slot.id().equals(id)).findFirst().orElseThrow();
    }

    private void saveSlot(Long id, LocalDateTime start, LocalDateTime end) {
        timeSlotRepository.save(new TimeSlot(id, KITCHEN_ID, start, end, 5));
    }

    private TimeSlot saveSlot(LocalDateTime start, LocalDateTime end) {
        TimeSlot slot = new TimeSlot(1L, KITCHEN_ID, start, end, 5);
        timeSlotRepository.save(slot);
        return slot;
    }

    private TimeSlotService createService(LocalDateTime now) {
        Clock fixedClock = Clock.fixed(now.atZone(TOMSK_ZONE).toInstant(), TOMSK_ZONE);
        return new TimeSlotService(kitchenRepository, timeSlotRepository, fixedClock);
    }

    private static LocalDateTime atDay(int day, int hour, int minute) {
        return LocalDateTime.of(2026, 12, day, hour, minute);
    }
}