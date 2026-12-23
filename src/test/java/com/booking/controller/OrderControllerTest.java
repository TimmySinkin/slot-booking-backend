package com.booking.controller;

import com.booking.domain.Order;
import com.booking.domain.OrderItem;
import com.booking.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Test
    void createOrder_returns201WithLocationAndOrderId() throws Exception {
        // given
        Order order = new Order(42L, 10L, 5L,
                List.of(new OrderItem(200L, "Шаурма классическая", 1,
                        new BigDecimal("250.00"))),"Без лука", Instant.parse("2026-12-08T03:00:00Z"));

        when(orderService.createOrder(eq(10L), eq(5L), anyList(), eq("Без лука"))).thenReturn(order);

        // when / then
        mockMvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON).content("""
                {
                "clientId": 10,
                "timeSlotId": 5,
                "items": [
                 {
                    "dishId": 200,
                    "quantity": 1
                 }
                ],
                "comment": "Без лука"
                }
                """))
        .andExpect(status().isCreated()).andExpect(header().string("Location", "/api/v1/orders/42")).
                andExpect(jsonPath("$.id").value(42));
    }
}
