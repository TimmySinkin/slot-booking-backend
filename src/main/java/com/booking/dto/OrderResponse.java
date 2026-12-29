package com.booking.dto;

import com.booking.domain.Order;
import com.booking.domain.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Long id,
        Long timeSlotId,
        String status,
        String comment,
        Instant createdAt,
        BigDecimal totalPrice,
        List<ItemResponse> items) {
    public record ItemResponse(Long dishId, int quantity, String dishName, BigDecimal price) {}
    static String mapStatus(OrderStatus status) {
        return switch (status) {
            case ACCEPTED -> "ACCEPTED";
            case COOKING ->  "COOKING";
            case READY ->  "READY";
            case COMPLETED -> "COMPLETED";
            case CANCELLED ->  "CANCELLED";
        };
    }
    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getTimeSlotId(),
                mapStatus(order.getStatus()),
                order.getComment(),
                order.getCreatedAt(),
                order.getTotalPrice(),
                order.getItems().stream()
                        .map(item -> new ItemResponse(
                                item.dishId(),
                                item.quantity(),
                                item.dishName(),
                                item.priceSnapshot()))
                        .toList()
        );
    }
}
