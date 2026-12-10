package com.booking.domain.repository;

import com.booking.domain.TimeSlot;


import java.util.Optional;

public interface TimeSlotRepository {
    TimeSlot save(TimeSlot timeSlot);
    Optional<TimeSlot> findById(Long id);
}
