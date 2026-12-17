package com.booking.domain;

import com.booking.domain.exception.ValidationException;

import java.math.BigDecimal;

public record OrderItem(Long dishId, String dishName, int quantity, BigDecimal priceSnapshot) {

    public OrderItem {
        if (dishName == null || dishName.isBlank()) {
            throw new ValidationException("Название блюда не может быть null или пустым");
        }
        if (quantity <= 0) {
            throw new ValidationException("Количество должно быть больше 0");
        }
        if (priceSnapshot == null || priceSnapshot.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Цена не может быть null или отрицательной");
        }
    }

    public BigDecimal getTotalPrice() {
        return priceSnapshot.multiply(BigDecimal.valueOf(quantity));
    }
}

