package com.booking.service;

import com.booking.domain.Kitchen;
import com.booking.domain.TimeSlot;
import com.booking.domain.exception.NotFoundException;
import com.booking.domain.exception.ValidationException;
import com.booking.domain.repository.KitchenRepository;
import com.booking.domain.repository.TimeSlotRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;

@Service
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

        // 4. Получаем слоты кухни, фильтруем и преобразуем
        ZoneId zone = kitchen.getTimeZone();

        return timeSlotRepository.findByKitchenId(kitchenId).stream()
                .filter(slot -> slot.getStartTime().toLocalDate().equals(date))
                .filter(slot -> !slot.hasStarted(zone, now))
                .filter(slot -> slot.getAvailableCapacity() > 0)
                .sorted(Comparator.comparing(TimeSlot::getStartTime))
                .map(slot -> toView(slot, zone))
                .toList();
    }

    private AvailableSlotView toView(TimeSlot slot, ZoneId zone) {
        return new AvailableSlotView(
                slot.getId(),
                slot.getStartTime().atZone(zone).toOffsetDateTime(),
                slot.getEndTime().atZone(zone).toOffsetDateTime(),
                slot.getAvailableCapacity()
        );
    }
}