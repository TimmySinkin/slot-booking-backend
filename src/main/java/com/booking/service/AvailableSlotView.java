package com.booking.service;

import java.time.OffsetDateTime;

public record AvailableSlotView(
        Long id,
        OffsetDateTime startTime,
        OffsetDateTime endTime,
        int availableCapacity
) {
}
