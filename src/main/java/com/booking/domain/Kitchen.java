package com.booking.domain;

import com.booking.domain.exception.ValidationException;

import java.time.ZoneId;

public class Kitchen {
    private final Long id;
    private final String name;
    private final ZoneId timeZone;

    public Kitchen(Long id, String name, ZoneId timeZone) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Название кухни не может быть пустым");
        }
        if (timeZone == null) {
            throw new ValidationException("Часовой пояс не может быть null");
        }
        this.id = id;
        this.name = name;
        this.timeZone = timeZone;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public ZoneId getTimeZone() { return timeZone; }
}

