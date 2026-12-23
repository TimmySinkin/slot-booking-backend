package com.booking.domain;

import com.booking.domain.exception.ConflictException;
import com.booking.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class TimeSlotTest {
    @ParameterizedTest(name = "{0}")
    @MethodSource("intervalCases")
    void overlaps_checksIntervalIntersectionInBothDirections(String caseName, LocalDateTime startA, LocalDateTime endA,
                                                             LocalDateTime startB, LocalDateTime endB, boolean expected
    ) {
        // given
        TimeSlot slotA = new TimeSlot(1L, 1L, startA, endA, 5);
        TimeSlot slotB = new TimeSlot(2L, 1L, startB, endB, 5);

        // when & then
        assertAll(
                () -> assertEquals(expected, slotA.overlaps(slotB), caseName + " (A -> B)"),
                () -> assertEquals(expected, slotB.overlaps(slotA), caseName + " (B -> A)"));
    }

    private static Stream<Arguments> intervalCases() {
        return Stream.of(
                // Зазор
                Arguments.of("Второй позже с зазором", at(10, 0),
                        at(11, 0), at(12, 0), at(13, 0), false),
                Arguments.of("Второй раньше с зазором", at(12, 0),
                        at(13, 0), at(10, 0), at(11, 0), false),

                // Стык границ
                Arguments.of("Стык вплотную", at(10, 0), at(11, 0),
                        at(11, 0), at(12, 0), false),
                Arguments.of("Обратный стык", at(11, 0), at(12, 0),
                        at(10, 0), at(11, 0), false),

                // Частичное пересечение
                Arguments.of("Наложение на конец", at(10, 0), at(12, 0),
                        at(11, 0), at(13, 0), true),
                Arguments.of("Наложение на начало", at(11, 0), at(13, 0),
                        at(10, 0), at(12, 0), true),

                // Вложение
                Arguments.of("Второй внутри первого", at(10, 0), at(14, 0),
                        at(11, 0), at(12, 0), true),
                Arguments.of("Первый внутри второго", at(11, 0), at(12, 0),
                        at(10, 0), at(14, 0), true),

                // Совпадение с одной из границ
                Arguments.of("Общее начало", at(10, 0), at(11, 0),
                        at(10, 0), at(12, 0), true),
                Arguments.of("Общий конец", at(10, 0), at(12, 0),
                        at(11, 0), at(12, 0), true),

                // Полное совпадение
                Arguments.of("Полное совпадение", at(10, 0), at(11, 0),
                        at(10, 0), at(11, 0), true),

                // Переход через полночь
                Arguments.of("Стык через полночь",
                        atDay(15, 23, 0), atDay(16, 1, 0),
                        atDay(16, 1, 0), atDay(16, 2, 0), false),
                Arguments.of(
                        "Стык ровно в полночь",
                        atDay(15, 23, 0), atDay(16, 0, 0),
                        atDay(16, 0, 0), atDay(16, 1, 0), false),
                Arguments.of("Пересечение через полночь",
                        atDay(15, 23, 0), atDay(16, 1, 0),
                        atDay(16, 0, 30), atDay(16, 2, 0), true)
        );
    }

    @Test
    void overlaps_whenDifferentKitchenWithSameTime_returnsTrue() {
        // given
        LocalDateTime start = at(10, 0);
        LocalDateTime end = at(11, 0);

        TimeSlot slotKitchen1 = new TimeSlot(1L, 1L, start, end, 5);
        TimeSlot slotKitchen2 = new TimeSlot(2L, 2L, start, end, 5);

        // when & then
        assertTrue(slotKitchen1.overlaps(slotKitchen2));
    }

    @Test
    void overlaps_whenOtherIsNull_throwsValidationException() {
        // given
        TimeSlot slot = new TimeSlot(1L, 1L, at(10, 0), at(11, 0), 5);

        // when & then
        assertThrows(ValidationException.class, () -> slot.overlaps(null));
    }

    @Test
    void reserve_whenItemsCountIsIntegerMaxValue_throwsConflictException() {
        // given
        TimeSlot slot = new TimeSlot(1L, 10L,
                LocalDateTime.of(2026, 12, 17, 12, 0),
                LocalDateTime.of(2026, 12, 17, 13, 0), 5);
        slot.reserve(1);

        // when & then
        assertThrows(ConflictException.class, () -> slot.reserve(Integer.MAX_VALUE));
        assertEquals(4, slot.getAvailableCapacity());
    }

    @Test
    void reserve_whenItemsCountEqualsAvailableCapacity_reservesAllAvailableCapacity() {
        // given
        TimeSlot slot = createTimeSlot(5);
        slot.reserve(1);

        // when
        slot.reserve(4);

        // then
        assertEquals(0, slot.getAvailableCapacity());
    }

    @Test
    void reserve_whenItemsCountExceedsAvailableCapacity_throwsConflictException() {
        // given
        TimeSlot slot = createTimeSlot(5);
        slot.reserve(1);

        // when & then
        assertThrows(ConflictException.class, () -> slot.reserve(5));
        assertEquals(4, slot.getAvailableCapacity());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void reserve_whenItemsCountIsNotPositive_throwsValidationException(int itemsCount) {
        // given
        TimeSlot slot = createTimeSlot(5);

        // when & then
        assertThrows(ValidationException.class, () -> slot.reserve(itemsCount));
        assertEquals(5, slot.getAvailableCapacity());
    }

    @Test
    void hasStarted_whenStartTimeIsBeforeNow_returnsTrue() {
        TimeSlot slot = new TimeSlot(1L, 1L,
                LocalDateTime.of(2026, 12, 8, 9, 59),
                LocalDateTime.of(2026, 12, 8, 11, 0), 3);

        Instant now = Instant.parse("2026-12-08T03:00:00Z");

        assertTrue(slot.hasStarted(ZoneId.of("Asia/Tomsk"), now));
    }

    @Test
    void hasStarted_whenStartTimeEqualsNow_returnsTrue() {
        TimeSlot slot = new TimeSlot(1L, 1L,
                LocalDateTime.of(2026, 12, 8, 10, 0),
                LocalDateTime.of(2026, 12, 8, 11, 0), 3);

        Instant now = Instant.parse("2026-12-08T03:00:00Z");

        assertTrue(slot.hasStarted(ZoneId.of("Asia/Tomsk"), now));
    }

    @Test
    void hasStarted_whenStartTimeIsAfterNow_returnsFalse() {
        TimeSlot slot = new TimeSlot(1L, 1L,
                LocalDateTime.of(2026, 12, 8, 10, 1),
                LocalDateTime.of(2026, 12, 8, 11, 0), 3);

        Instant now = Instant.parse("2026-12-08T03:00:00Z");

        assertFalse(slot.hasStarted(ZoneId.of("Asia/Tomsk"), now));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("hasStartedTimeZoneCases")
    void hasStarted_usesProvidedTimeZone(
            String caseName, ZoneId timeZone, LocalDateTime startTime, Instant now, boolean expected) {
        TimeSlot slot = new TimeSlot(1L, 1L, startTime, startTime.plusHours(1), 3);

        assertEquals(expected, slot.hasStarted(timeZone, now));
    }

    private static Stream<Arguments> hasStartedTimeZoneCases() {
        return Stream.of(
                // В Москве слот уже начался, в UTC ещё нет
                Arguments.of("Использует московскую зону вместо UTC", ZoneId.of("Europe/Moscow"),
                        LocalDateTime.of(2026, 12, 9, 1, 0),
                        Instant.parse("2026-12-08T23:00:00Z"), true),

                // В Москве слот ещё не начался, в Томске уже начался бы
                Arguments.of("Использует московскую зону вместо Asia/Tomsk",
                        ZoneId.of("Europe/Moscow"),
                        LocalDateTime.of(2026, 12, 8, 6, 0),
                        Instant.parse("2026-12-08T00:00:00Z"), false)
        );
    }

    @Test
    void constructor_whenKitchenIdIsNull_throwsValidationException() {
        assertThrows(ValidationException.class, () -> new TimeSlot(1L, null,
                LocalDateTime.of(2026, 12, 8, 10, 0),
                LocalDateTime.of(2026, 12, 8, 11, 0), 3));
    }

    @Test
    void hasStarted_whenTimeZoneIsNull_throwsValidationException() {
        TimeSlot slot = createTimeSlot(5);

        assertThrows(ValidationException.class,
                () -> slot.hasStarted(null, Instant.parse("2026-12-08T07:00:00Z")));
    }

    @Test
    void hasStarted_whenNowIsNull_throwsValidationException() {
        TimeSlot slot = createTimeSlot(5);

        assertThrows(ValidationException.class, () -> slot.hasStarted(ZoneId.of("Europe/Moscow"), null));
    }

    private TimeSlot createTimeSlot(int capacity) {
        return new TimeSlot(1L, 10L, LocalDateTime.of(2026, 12, 17, 12, 0),
                LocalDateTime.of(2026, 12, 17, 13, 0), capacity);
    }

    private static LocalDateTime at(int hour, int minute) {
        return LocalDateTime.of(2026, 12, 15, hour, minute);
    }

    private static LocalDateTime atDay(int day, int hour, int minute) {
        return LocalDateTime.of(2026, 12, day, hour, minute);
    }

    @Test
    void reserve_whenItemsCountExceedIntegerMaxValue_throwsConflictException() {
        // given
        TimeSlot slot = createTimeSlot(5);

        // when + then
        assertThrows(ConflictException.class, () -> slot.reserve(Integer.MAX_VALUE+1L));
        assertEquals(5, slot.getAvailableCapacity());
    }
}
