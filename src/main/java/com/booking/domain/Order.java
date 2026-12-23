package com.booking.domain;

import com.booking.domain.exception.ValidationException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class Order {

    private final Long id;
    private final Long clientId;
    private final Long timeSlotId;
    private final List<OrderItem> items;
    private final String comment;
    private final OrderStatus status;
    private final Instant createdAt;
    public static final int MAX_COMMENT_LENGTH = 200;

    public Order(Long id, Long clientId, Long timeSlotId, List<OrderItem> items, String comment, Instant createdAt) {
        if (id == null) {
            throw new ValidationException("Идентификатор заказа не может быть null");
        }
        if (clientId == null) {
            throw new ValidationException("Идентификатор клиента не может быть null");
        }
        if (timeSlotId == null) {
            throw new ValidationException("Идентификатор временного слота не может быть null");
        }
        if (items == null || items.isEmpty()) {
            throw new ValidationException("Заказ не может быть пустым: " + (items == null ? "null" : "пустой список"));
        }
        if (comment != null && comment.length() > MAX_COMMENT_LENGTH) {
            throw new ValidationException("Комментарий не должен превышать 200 символов. " + MAX_COMMENT_LENGTH + " символов. Передано символов: " + comment.length());
        }
        if (createdAt == null) {
            throw new ValidationException("Время создания заказа не может быть null");
        }

        this.id = id;
        this.clientId = clientId;
        this.timeSlotId = timeSlotId;
        this.items = List.copyOf(items);
        this.comment = comment;
        this.status = OrderStatus.ACCEPTED;
        this.createdAt = createdAt;
    }

    public long getTotalMainDishesCount() {
        return items.stream().mapToLong(OrderItem::quantity).sum();
    }

    public BigDecimal getTotalPrice() {
        return items.stream().map(OrderItem::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String getComment() {
        return comment;
    }

    public Long getId() {
        return id;
    }

    public Long getClientId() {
        return clientId;
    }

    public Long getTimeSlotId() {
        return timeSlotId;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
