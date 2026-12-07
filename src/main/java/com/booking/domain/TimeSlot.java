package com.booking.domain;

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
            throw new IllegalArgumentException("Время окончания должно быть позже времени начала");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Лимит слота должен быть больше 0");
        }
        this.id = id;
        this.kitchenId = kitchenId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.capacity = capacity;
        this.reserved = 0;
    }

    public void reserve(int itemsCount) {
        if (reserved + itemsCount > capacity) {
            throw new IllegalStateException("В слоте недостаточно свободных мест");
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

