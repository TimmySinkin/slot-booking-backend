package com.booking.domain;

public enum OrderStatus {
    ACCEPTED,       // Принят
    COOKING,        // Готовится
    READY,          // Готов к выдаче
    COMPLETED,      // Выдан
    CANCELLED       // Отменён
}
