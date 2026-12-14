package com.booking.service;

import com.booking.domain.exception.NotFoundException;
import com.booking.domain.exception.ValidationException;

import java.time.LocalDate;
import java.util.List;

public class TimeSlotService {

    /**
     * Возвращает список доступных для бронирования слотов кухни на указанную календарную дату.
     * <p>
     * Правила отбора и сортировки:
     * <ul>
     *   <li>Календарный день {@code [00:00, 00:00 след. дня)} определяется в часовом поясе кухни ({@code Kitchen.timeZone}).</li>
     *   <li>Слот относится к дню по своему времени начала ({@code startTime}), включая слоты через полночь.</li>
     *   <li>В выдачу попадают только ещё не начавшиеся слоты ({@code startTime > now}) со свободными местами ({@code availableCapacity > 0}).</li>
     *   <li>Результат отсортирован по возрастанию {@code startTime}, а время в {@link AvailableSlotView} приведено к смещению кухни.</li>
     *   <li>Если свободных слотов нет (включая прошедшие даты), возвращается пустой список.</li>
     * </ul>
     *
     * @param kitchenId идентификатор кухни
     * @param date      календарная дата в часовом поясе кухни
     * @return неизменяемый список доступных слотов, отсортированный по времени начала
     * @throws ValidationException если {@code kitchenId} или {@code date} равны {@code null} (HTTP 400)
     * @throws NotFoundException   если кухня с указанным {@code kitchenId} не найдена (HTTP 404)
     */
    public List<AvailableSlotView> findAvailableSlots(Long kitchenId, LocalDate date) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}