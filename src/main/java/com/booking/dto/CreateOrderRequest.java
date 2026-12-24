package com.booking.dto;


import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record CreateOrderRequest(
        @NotNull
        Long clientId,
        @NotNull
        Long timeSlotId,
        @NotEmpty
        List<@NotNull @Valid Item> items,
        String comment) {
    public record Item(
            @NotNull
            Long dishId,
            @Positive
            int quantity) {}
}
