package com.booking.dto;


import com.booking.domain.Order;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateOrderRequest(
        @NotNull
        Long clientId,
        @NotNull
        Long timeSlotId,
        @NotEmpty
        List<@NotNull @Valid Item> items,
        @Size(max = Order.MAX_COMMENT_LENGTH)
        String comment) {
    public record Item(
            @NotNull
            Long dishId,
            @Positive
            int quantity) {}
}
