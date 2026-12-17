package com.booking.domain;

import com.booking.domain.exception.ConflictException;
import com.booking.domain.exception.ValidationException;

import java.time.LocalDateTime;

public class TimeSlot {
    private final Long id;
    private final Long kitchenId;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private int capacity;
    private int reserved;

    public TimeSlot(Long id, Long kitchenId, LocalDateTime startTime, LocalDateTime endTime, int capacity) {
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

    public boolean overlaps(TimeSlot other) {
        if (other == null) {
            throw new ValidationException("Другой временной слот не может быть null");
        }
        return startTime.isBefore(other.endTime) && other.startTime.isBefore(endTime);
    }

    public void reserve(int itemsCount) {
        if (itemsCount <= 0) {
            throw new ValidationException(
                    "Количество резервируемых мест должно быть больше 0. Передано: " + itemsCount);
        }
        if (itemsCount > getAvailableCapacity()) {
            throw new ConflictException("Недостаточно мест в слоте с id = " + id + ". Запрошено мест: "
                    + itemsCount + ", доступно мест: " + getAvailableCapacity());
        }
        this.reserved += itemsCount;
    }

    public int getAvailableCapacity() {
        return capacity - reserved;
    }

    public Long getId() { return id; }
    public Long getKitchenId() { return kitchenId; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public int getCapacity() { return capacity; }
    public int getReserved() { return reserved; }
}