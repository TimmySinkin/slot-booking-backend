package com.booking.controller;

import com.booking.domain.Order;
import com.booking.dto.CreateOrderRequest;
import com.booking.dto.OrderResponse;
import com.booking.service.OrderItemInput;
import com.booking.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
           @Valid @RequestBody CreateOrderRequest request) {
        List<OrderItemInput> items = request.items().stream().map(item -> new OrderItemInput(item.dishId(),
                item.quantity())).toList();
        Order order = orderService.createOrder(request.clientId(), request.timeSlotId(), items, request.comment());
        URI location = URI.create("/api/v1/orders/" + order.getId());
        return ResponseEntity.created(location).body(OrderResponse.from(order));
    }
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) {
        Order order = orderService.getOrder(id);
        return ResponseEntity.ok(OrderResponse.from(order));
    }
}
