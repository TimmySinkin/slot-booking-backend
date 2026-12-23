package com.booking.infrastructure;

import com.booking.domain.TimeSlot;
import com.booking.domain.repository.TimeSlotRepository;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class InMemoryTimeSlotRepository implements TimeSlotRepository {
    private final Map<Long, TimeSlot> slots = new HashMap<>();

    @Override
    public List<TimeSlot> findByKitchenId(Long kitchenId) {
        return slots.values().stream().filter(slot -> slot.getKitchenId().equals(kitchenId)).toList();
    }

    @Override
    public TimeSlot save(TimeSlot timeSlot) {
        // 1. Сначала кладём в мапу
        slots.put(timeSlot.getId(), timeSlot);
        // 2. Возвращаем сам сохранённый слот (а не результат put)
        return timeSlot;
    }

    @Override
    public Optional<TimeSlot> findById(Long id) {
        // 1. Достаём слот по ID (будет null, если такого нет)
        TimeSlot foundSlot = slots.get(id);
        // 2. Оборачиваем в Optional (если null — вернётся пустой Optional)
        return Optional.ofNullable(foundSlot);
    }

}
