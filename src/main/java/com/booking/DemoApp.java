package com.booking;

import com.booking.domain.*;
import com.booking.domain.exception.ConflictException;
import com.booking.domain.exception.NotFoundException;
import com.booking.domain.exception.ValidationException;
import com.booking.infrastructure.InMemoryDishRepository;
import com.booking.infrastructure.InMemoryKitchenRepository;
import com.booking.infrastructure.InMemoryOrderRepository;
import com.booking.infrastructure.InMemoryTimeSlotRepository;
import com.booking.service.AvailableSlotView;
import com.booking.service.OrderItemInput;
import com.booking.service.OrderService;
import com.booking.service.TimeSlotService;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DemoApp {
    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public static void main(String[] args) {

        // 1. Создаём часы и репозитории
        Clock clock = Clock.systemUTC();
        InMemoryTimeSlotRepository timeSlotRepository = new InMemoryTimeSlotRepository();
        InMemoryOrderRepository orderRepository = new InMemoryOrderRepository();
        InMemoryKitchenRepository kitchenRepository = new InMemoryKitchenRepository();
        InMemoryDishRepository dishRepository = new InMemoryDishRepository();

        // 2. Создание кухни и её сохранение
        Kitchen kitchen = new Kitchen(1L, "Шаурма №1", ZoneId.of("Asia/Tomsk"));
        kitchenRepository.save(kitchen);

        // 3. Добавляем блюдо в каталог
        dishRepository.save(new Dish(1L, "Шаурма классическая", new BigDecimal("250.00")));

        // 4. Создаём сервисы
        OrderService orderService = new OrderService(kitchenRepository, timeSlotRepository, orderRepository,dishRepository, clock);
        TimeSlotService timeSlotService = new TimeSlotService(kitchenRepository, timeSlotRepository, clock);

        // 5. Создаём временные слоты
        LocalDateTime now = LocalDateTime.now(clock.withZone(kitchen.getTimeZone()));

        TimeSlot futureSlot = new TimeSlot(1L, 1L, now.plusMinutes(30), now.plusMinutes(90), 3);
        TimeSlot startedSlot = new TimeSlot(2L, 1L, now.minusMinutes(10), now.plusMinutes(50), 3);

        timeSlotRepository.save(futureSlot);
        timeSlotRepository.save(startedSlot);

        // Сценарий 0: поиск свободных слотов
        printHeader("Сценарий 0: поиск свободных слотов на дату");

        List<AvailableSlotView> availableSlotViews = timeSlotService.findAvailableSlots(
                kitchen.getId(), futureSlot.getStartTime().toLocalDate());

        if (availableSlotViews.isEmpty()) {
            System.out.println("Слотов нет");
        } else {
            for (AvailableSlotView slot : availableSlotViews) {
                System.out.println("Id: " + slot.id() + " время: " + slot.startTime() + " - " + slot.endTime()
                        + ", свободных мест: " + slot.availableCapacity());
            }
        }

        // 6. Создаём входные данные позиции заказа
        List<OrderItemInput> items = List.of(new OrderItemInput(
                1L, 2));

        // Сценарий 1: успешное оформление заказа
        printHeader("Сценарий 1: успешное оформление заказа");

        Order order = orderService.createOrder(1L, 1L, items, "Без лука");

        System.out.println("Заказ принят!");
        System.out.println("ID заказа: " + order.getId());
        System.out.println("Статус заказа: " + order.getStatus());
        System.out.println("Итоговая сумма: " + order.getTotalPrice());
        System.out.println("Время создания: " + order.getCreatedAt()
                .atZone(kitchen.getTimeZone()).format(DATE_TIME_FORMATTER));

        TimeSlot savedSlot = timeSlotRepository.findById(1L).orElseThrow();

        System.out.println("Зарезервировано мест: " + savedSlot.getReserved());
        System.out.println("Осталось мест: " + savedSlot.getAvailableCapacity());

        // Сценарий 2: недостаточно мест
        runNegativeScenario("Сценарий 2: отказ из-за нехватки мест", () -> orderService.createOrder(
                        2L, 1L, items, "Ещё две шаурмы"),
                ConflictException.class);

        // Сценарий 3: слот уже начался
        runNegativeScenario("Сценарий 3: слот уже начался", () -> orderService.createOrder(
                        3L, 2L, items, "Заказ после начала слота"),
                ConflictException.class);

        // Сценарий 4: пустой заказ
        runNegativeScenario("Сценарий 4: попытка создать пустой заказ", () -> orderService.createOrder(
                        4L, 103L, List.of(), "Пустой заказ"),
                ValidationException.class);

        // Сценарий 5: слот не найден
        runNegativeScenario("Сценарий 5: слот не найден", () -> orderService.createOrder(
                        5L, 999L, items, "Заказ на несуществующий слот"),
                NotFoundException.class);
    }

    // Выполняет негативный сценарий и проверяет, что возникло ожидаемое исключение.
    private static void runNegativeScenario(
            String title,
            Runnable action,
            Class<? extends RuntimeException> expectedException
    ) {
        printHeader(title);

        try {
            action.run();

            System.out.println("ОШИБКА: заказ неожиданно принят!");

        } catch (RuntimeException e) {
            if (expectedException.isInstance(e)) {
                System.out.println("Заказ отклонён!");
                System.out.println("Причина: " + e.getMessage());
            } else {
                System.out.println(
                        "ОШИБКА: ожидалось " +
                                expectedException.getSimpleName() +
                                ", пришло " +
                                e.getClass().getSimpleName()
                );
                System.out.println("Причина: " + e.getMessage());
            }
        }
    }
    private static void printHeader(String title) {
        System.out.println("\n=== " + title + " ===");
    }
}