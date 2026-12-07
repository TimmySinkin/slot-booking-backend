package com.booking.domain;

import java.math.BigDecimal;

public class OrderItem {
    private final Long dishId;
    private final String dishName;
    private final int quantity;
    private final BigDecimal priceSnapshot; // снимок цены на момент заказа

    public OrderItem(Long dishId, String dishName, int quantity, BigDecimal priceSnapshot) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество должно быть больше 0");
        }
        this.dishId = dishId;
        this.dishName = dishName;
        this.quantity = quantity;
        this.priceSnapshot = priceSnapshot;
    }

    public int getQuantity() { return quantity; }
    public BigDecimal getPriceSnapshot() { return priceSnapshot; }
}

