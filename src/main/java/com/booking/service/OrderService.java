package com.booking.service;

import com.booking.domain.*;
import com.booking.domain.exception.ConflictException;
import com.booking.domain.exception.NotFoundException;
import com.booking.domain.exception.ValidationException;
import com.booking.domain.repository.DishRepository;
import com.booking.domain.repository.KitchenRepository;
import com.booking.domain.repository.OrderRepository;
import com.booking.domain.repository.TimeSlotRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class OrderService {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private final KitchenRepository kitchenRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final OrderRepository orderRepository;
    private final DishRepository dishRepository;
    private final Clock clock;

    public OrderService(KitchenRepository kitchenRepository, TimeSlotRepository timeSlotRepository, OrderRepository orderRepository, DishRepository dishRepository, Clock clock) {
        this.kitchenRepository = kitchenRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.orderRepository = orderRepository;
        this.dishRepository = dishRepository;
        this.clock = clock;
    }

    public Order createOrder(Long clientId, Long timeSlotId, List<OrderItemInput> items, String comment) {
        // 1. Проверяем весь входной запрос
        validateRequest(clientId, timeSlotId, items, comment);

        // 2. Получаем текущее время из Clock и сразу валидируем сам заказ (ошибки 400 до 404)
        Instant now = Instant.now(clock);

        // Преобразуем входные данные в полноценные OrderItem
        List<OrderItem> orderItems = items.stream().map(input -> {
            Dish dish = dishRepository.findById(input.dishId()).orElseThrow(
                    () -> new NotFoundException("Блюда с id = " + input.dishId() + " не найдено"));
            return  new OrderItem(dish.getId(), dish.getName(), input.quantity(), dish.getPrice());
        }).toList();

        Order order = new Order(orderRepository.nextId(), clientId, timeSlotId, orderItems, comment, now);

        // 3. Находим слот (ошибка 404, если слота нет)
        TimeSlot slot = timeSlotRepository.findById(timeSlotId)
                .orElseThrow(() -> new NotFoundException("Слот с id=" + timeSlotId + " не найден"));

        // 4. Находим кухню
        Kitchen kitchen = kitchenRepository.findById(slot.getKitchenId())
                .orElseThrow(() -> new NotFoundException("Кухня с id = " + slot.getKitchenId() + " не найдена"));

        // 5. Проверяем время слота (ошибка 409, если слот уже начался)
        if (slot.hasStarted(kitchen.getTimeZone(), now)) {
            throw new ConflictException("Слот с id = " + timeSlotId + " уже начался или прошёл. Время начала: " +
                    slot.getStartTime().format(DATE_TIME_FORMATTER) +
                    ", текущее время: " + now.atZone(kitchen.getTimeZone()).format(DATE_TIME_FORMATTER)
            );
        }

        // 6. Резервируем место в слоте (ошибка 409, если мест не хватает)
        slot.reserve(order.getTotalMainDishesCount());

        // 7. Сохраняем изменения и возвращаем заказ
        timeSlotRepository.save(slot);
        return orderRepository.save(order);
    }

    public Order getOrder(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new NotFoundException("Заказ с id = " + id + " не найден"));
    }

    private void validateRequest(Long clientId, Long timeSlotId, List<OrderItemInput> items, String comment) {
        if (clientId == null) {
            throw new ValidationException("Идентификатор клиента не может быть null");
        }
        if (timeSlotId == null) {
            throw new ValidationException("Идентификатор временного слота не может быть null");
        }
        if (items == null || items.isEmpty()) {
            throw new ValidationException("Заказ не может быть пустым");
        }
        if (comment != null && comment.length() > Order.MAX_COMMENT_LENGTH) {
            throw new ValidationException("Комментарий не должен превышать "+ Order.MAX_COMMENT_LENGTH +
                    " символов. Передано: " + comment.length());
        }
        for (OrderItemInput input : items) {
            if (input == null) {
                throw new ValidationException("Позиция заказа не может быть null");
            }
            if (input.dishId() == null) {
                throw new ValidationException("Идентификатор блюда не может быть null");
            }
            if (input.quantity() <= 0) {
                throw new ValidationException("Количество должно быть больше 0");
            }
        }
    }
}
