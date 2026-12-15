package com.booking.infrastructure;

import com.booking.domain.TimeSlot;
import com.booking.domain.repository.TimeSlotRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryTimeSlotRepository implements TimeSlotRepository {
    private final Map<Long, TimeSlot> slots = new HashMap<>();

    @Override
    public List<TimeSlot> findByKitchenId(Long kitchenId) {
        return slots.values().stream().filter(slot -> slot.getKitchenId().equals(kitchenId)).toList();}

    @Override
    public TimeSlot save(TimeSlot timeSlot) {
        slots.put(timeSlot.getId(), timeSlot); // 1. Сначало кладём в мапу
        return timeSlot;                      // 2. Возвращаем сам сохранённый слот (а не результат put)
    }

    @Override
    public Optional<TimeSlot> findById(Long id) {
        TimeSlot foundSlot = slots.get(id);    // 1. Достаём слот по ID (будет null, если такого нет)
        return Optional.ofNullable(foundSlot); // 2. Оборачиваем в Optional (если null — вернётся пустой Optional)
    }

}
