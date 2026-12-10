package com.booking.domain;

import com.booking.domain.exception.ValidationException;

import java.math.BigDecimal;

public class OrderItem {

    private final Long dishId;
    private final String dishName;
    private final int quantity;
    private final BigDecimal priceSnapshot;

    public OrderItem(Long dishId, String dishName, int quantity, BigDecimal priceSnapshot) {
        if (quantity <= 0) {
            throw new ValidationException("Количество должно быть больше 0");
        }
        if (priceSnapshot == null ||
                priceSnapshot.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Цена не может быть null или отрицательной");
        }

        this.dishId = dishId;
        this.dishName = dishName;
        this.quantity = quantity;
        this.priceSnapshot = priceSnapshot;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getPriceSnapshot() {
        return priceSnapshot;
    }

    public BigDecimal getTotalPrice() {
        return priceSnapshot.multiply(BigDecimal.valueOf(quantity));
    }
}

