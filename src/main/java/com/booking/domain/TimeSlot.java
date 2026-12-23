package com.booking.domain;

import com.booking.domain.exception.ConflictException;
import com.booking.domain.exception.ValidationException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class TimeSlot {
    private final Long id;
    private final Long kitchenId;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final int capacity;
    private int reserved;

    public TimeSlot(Long id, Long kitchenId, LocalDateTime startTime, LocalDateTime endTime, int capacity) {
        if (startTime == null || endTime == null) {
            throw new ValidationException("Время начала и окончания слота не могут быть null");
        }
        if (kitchenId == null) {
            throw new ValidationException("Идентификатор кухни не может быть null");
        }
        if (!endTime.isAfter(startTime)) {
            throw new ValidationException("Время окончания должно быть позже времени начала. " + "Время начала: " + startTime + ", время окончания: " + endTime);
        }
        if (capacity <= 0) {
            throw new ValidationException("Лимит слота должен быть больше 0. Указанный лимит: " + capacity);
        }

        this.id = id;
        this.kitchenId = kitchenId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.capacity = capacity;
        this.reserved = 0;
    }

    public boolean hasStarted(ZoneId timeZone, Instant now) {
        if (timeZone == null) {
            throw new ValidationException("Часовой пояс не может быть null");
        }
        if (now == null) {
            throw new ValidationException("Текущее время не может быть null");
        }
        return !startTime.atZone(timeZone).toInstant().isAfter(now);
    }

    public boolean overlaps(TimeSlot other) {
        if (other == null) {
            throw new ValidationException("Другой временной слот не может быть null");
        }
        return startTime.isBefore(other.endTime) && other.startTime.isBefore(endTime);
    }

    public void reserve(long itemsCount) {
        if (itemsCount <= 0) {
            throw new ValidationException("Количество резервируемых мест должно быть больше 0. Передано: " + itemsCount);
        }
        if (itemsCount > capacity - reserved) {throw new ConflictException("Недостаточно мест в слоте с id = " + id +
                ". Запрошено мест: " + itemsCount + ", доступно мест: " + (capacity - reserved));
        }
        // itemsCount уже проверен: не больше свободной вместимости (int), приведение безопасно
        reserved += (int)itemsCount;
    }

    public int getAvailableCapacity() {
        return capacity - reserved;
    }

    public Long getId() {
        return id;
    }

    public Long getKitchenId() {
        return kitchenId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getReserved() {
        return reserved;
    }
}