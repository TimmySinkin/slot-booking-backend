package com.booking.service;

import com.booking.domain.Kitchen;
import com.booking.domain.TimeSlot;
import com.booking.domain.exception.NotFoundException;
import com.booking.domain.exception.ValidationException;
import com.booking.domain.repository.KitchenRepository;
import com.booking.domain.repository.TimeSlotRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class TimeSlotService {

    private final KitchenRepository kitchenRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final Clock clock;

    public TimeSlotService(KitchenRepository kitchenRepository, TimeSlotRepository timeSlotRepository, Clock clock) {
        this.kitchenRepository = kitchenRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.clock = clock;
    }

    public List<AvailableSlotView> findAvailableSlots(Long kitchenId, LocalDate date) {

        // 1. Проверяем входные данные
        if (kitchenId == null || date == null) {
            throw new ValidationException("Идентификатор кухни и дата не могут быть null");
        }

        // 2. Находим кухню
        Kitchen kitchen = kitchenRepository.findById(kitchenId).orElseThrow(() -> new NotFoundException(
                "Кухня с id = " + kitchenId + " не найдена"));

        // 3. Получаем текущее время
        Instant now = Instant.now(clock);

        // 4. Получаем слоты кухни, фильтруем, сортируем и преобразуем
        return timeSlotRepository.findByKitchenId(kitchenId).stream()
                .filter(slot -> slot.getStartTime().toLocalDate().equals(date))
                .filter(slot -> slot.getStartTime().atZone(kitchen.getTimeZone())
                        .toInstant().isAfter(now)).filter(slot -> slot.getAvailableCapacity() > 0)
                .sorted(Comparator.comparing(TimeSlot::getStartTime)).map(slot -> new AvailableSlotView(
                        slot.getId(), slot.getStartTime().atZone(kitchen.getTimeZone())
                                .toOffsetDateTime(), slot.getEndTime().atZone(kitchen.getTimeZone())
                                .toOffsetDateTime(), slot.getAvailableCapacity())).toList();
    }
}