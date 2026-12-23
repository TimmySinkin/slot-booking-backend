package com.booking.domain;

import com.booking.domain.exception.ValidationException;

import java.math.BigDecimal;

public class Dish {
    private final Long id;
    private final String name;
    private final BigDecimal price;
    public Dish(Long id, String name, BigDecimal price) {
        if (id == null) {
            throw new ValidationException("ID блюда не может быть  null");
        }
        if (name == null || name.isBlank()) {
            throw new ValidationException("Название блюда не может быть пустым");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Цена не может быть null или отрицательной");
        }
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
}
