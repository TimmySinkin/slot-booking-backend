package com.booking.dto;

import java.util.List;

public record CreateOrderRequest(Long clientId, Long timeSlotId, List<Item> items, String comment) {
    public record Item(Long dishId, int quantity) {}
}
