package com.booking.dto;

import com.booking.domain.Order;

public record OrderResponse(Long id) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(order.getId());
    }
}
