package com.booking.domain.repository;

import com.booking.domain.TimeSlot;


import java.util.List;
import java.util.Optional;

public interface TimeSlotRepository {
    List<TimeSlot> findByKitchenId(Long kitchenId);
    TimeSlot save(TimeSlot timeSlot);
    Optional<TimeSlot> findById(Long id);
}
