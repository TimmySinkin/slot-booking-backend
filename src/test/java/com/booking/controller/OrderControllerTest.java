package com.booking.controller;

import com.booking.domain.Order;
import com.booking.domain.OrderItem;
import com.booking.domain.exception.ConflictException;
import com.booking.domain.exception.NotFoundException;
import com.booking.domain.exception.ValidationException;
import com.booking.service.OrderItemInput;
import com.booking.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.junit.jupiter.params.ParameterizedTest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Test
    void createOrder_returns201WithLocationAndFullBody() throws Exception {
        // given
        ArgumentCaptor<List<OrderItemInput>> itemsCaptor = ArgumentCaptor.forClass(List.class);
        Order order = sampleOrder();

        when(orderService.createOrder(eq(10L), eq(5L), anyList(), eq("Без лука"))).thenReturn(order);

        // when / then
        mockMvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON).content("""
                {
                "clientId": 10,
                "timeSlotId": 5,
                "items": [
                 {
                    "dishId": 200,
                    "quantity": 2
                 },
                 {
                    "dishId": 300,
                    "quantity": 3
                 }
                ],
                "comment": "Без лука"
                }
                """))
        .andExpect(status().isCreated()).andExpect(header().string("Location", "/api/v1/orders/42"))
        .andExpect(jsonPath("$.id").value(42))
        .andExpect(jsonPath("$.timeSlotId").value(5))
        .andExpect(jsonPath("$.status").value("ACCEPTED"))
        .andExpect(jsonPath("$.comment").value("Без лука"))
        .andExpect(jsonPath("$.createdAt").value("2026-12-08T03:00:00Z"))
        .andExpect(jsonPath("$.totalPrice").value(1040.00))
        .andExpect(jsonPath("$.items.length()").value(2))

        .andExpect(jsonPath("$.items[0].dishId").value(200))
        .andExpect(jsonPath("$.items[0].quantity").value(2))
        .andExpect(jsonPath("$.items[0].dishName").value("Шаурма классическая"))
        .andExpect(jsonPath("$.items[0].price").value(250.00))

        .andExpect(jsonPath("$.items[1].dishId").value(300))
        .andExpect(jsonPath("$.items[1].quantity").value(3))
        .andExpect(jsonPath("$.items[1].dishName").value("Бургер"))
        .andExpect(jsonPath("$.items[1].price").value(180.00));

        verify(orderService).createOrder(eq(10L), eq(5L), itemsCaptor.capture(), eq("Без лука"));
        List<OrderItemInput> capturedItems = itemsCaptor.getValue();
        assertEquals(2, capturedItems.size());
        assertEquals(200L, capturedItems.get(0).dishId());
        assertEquals(2, capturedItems.get(0).quantity());
        assertEquals(300L, capturedItems.get(1).dishId());
        assertEquals(3, capturedItems.get(1).quantity());
    }

    @Test
    void createOrder_whenCommentHasMaxLength_returns201() throws Exception {
        String comment = "x".repeat(Order.MAX_COMMENT_LENGTH);
        Order order = new Order(42L, 10L,5L,
                List.of(
                        new OrderItem(200L, "Шаурма классическая", 2,
                                new BigDecimal("250.00"))),
                comment, Instant.parse("2026-12-08T03:00:00Z"));

        when(orderService.createOrder(eq(10L), eq(5L), anyList(), eq(comment))).thenReturn(order);
        mockMvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "clientId": 10,
                            "timeSlotId": 5,
                            "items": [
                                {"dishId": 200, "quantity": 2}
                            ],
                            "comment": "%s"
                        }
                        """.formatted(comment)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/orders/42"))
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.comment").value(comment));
        verify(orderService).createOrder(eq(10L), eq(5L), anyList(), eq(comment));
    }

    @Test
    void getOrder_returns200WithFullBody() throws Exception {
        // given
        Order order = sampleOrder();
        when(orderService.getOrder(42L)).thenReturn(order);

        // when / then
        mockMvc.perform(get("/api/v1/orders/42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.timeSlotId").value(5))
                .andExpect(jsonPath("$.status").value("ACCEPTED"))
                .andExpect(jsonPath("$.comment").value("Без лука"))
                .andExpect(jsonPath("$.createdAt").value("2026-12-08T03:00:00Z"))
                .andExpect(jsonPath("$.totalPrice").value(1040.00))
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.items[0].dishId").value(200))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.items[0].dishName").value("Шаурма классическая"))
                .andExpect(jsonPath("$.items[0].price").value(250.00))
                .andExpect(jsonPath("$.items[1].dishId").value(300))
                .andExpect(jsonPath("$.items[1].quantity").value(3))
                .andExpect(jsonPath("$.items[1].dishName").value("Бургер"))
                .andExpect(jsonPath("$.items[1].price").value(180.00));
        verify(orderService).getOrder(42L);
    }

    @Test
    void getOrder_whenIdIsNotNumeric_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/orders/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400));
        verifyNoInteractions(orderService);
    }

    @Test
    void getOrder_whenOrderNotFound_returns404() throws Exception {
        // given
        when(orderService.getOrder(42L)).thenThrow(new NotFoundException("Заказ не найден"));

        // when / then
        mockMvc.perform(get("/api/v1/orders/42"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Заказ не найден"));
        verify(orderService).getOrder(42L);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidOrderRequest")
    void createOrder_whenRequestIsInvalid_returns400(String scenario, String requestBody) throws Exception {
        mockMvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isBadRequest()).andExpect(content()
                        .contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400));
        verifyNoInteractions(orderService);
    }

    static Stream<Arguments> invalidOrderRequest() {
        return Stream.of(
                Arguments.of("empty body", "{}"),
                Arguments.of("empty items",
                        """
                         {"clientId":1, "timeSlotId":2, "items":[], "comment": "Test"}
                        """),
                Arguments.of("null item",
                        """
                         {"clientId":1, "timeSlotId":2, "items":[null], "comment": "Test"}
                        """),
                Arguments.of("zero quantity",
                        """
                         {"clientId":1, "timeSlotId":2, "items":[{"dishId":1, "quantity":0}], "comment": "Test"}
                        """),
                Arguments.of("missing clientId",
                        """
                         {"timeSlotId":2, "items":[{"dishId":1, "quantity":1}], "comment": "Test"}
                        """),
                Arguments.of("missing timeSlotId",
                        """
                         {"clientId":1, "items":[{"dishId":1, "quantity":1}], "comment": "Test"}
                        """),
                Arguments.of("missing dishId",
                        """
                         {"clientId":1,"timeSlotId":2, "items":[{"quantity":1}], "comment": "Test"}
                        """),
                Arguments.of("malformed json", "{"),
                Arguments.of("comment exceeds max length",
                        """
                        {"clientId":1, "timeSlotId":2, "items":[{"dishId":1, "quantity":1}],
                         "comment": "%s"}
                        """.formatted("x".repeat(Order.MAX_COMMENT_LENGTH + 1)))
        );
    }

    @Test
    void createOrder_whenContentTypeUnsupported_returns415() throws Exception {
        mockMvc.perform(post("/api/v1/orders").contentType(MediaType.TEXT_PLAIN).content("plain text"))
                .andExpect(status().isUnsupportedMediaType()).andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(415));
        verifyNoInteractions(orderService);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("serviceExceptions")
    void createOrder_whenServiceThrowsException_returnsProblemDetail(
            RuntimeException exception, int expectedStatus, String expectedDetail) throws Exception {
        when(orderService.createOrder(eq(10L), eq(5L), anyList(), eq("Без лука")))
                .thenThrow(exception);

        mockMvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                         {"clientId": 10,"timeSlotId": 5,"items": [{"dishId": 1, "quantity": 2}],"comment": "Без лука"}
                         """))
                .andExpect(status().is(expectedStatus)).andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(expectedStatus))
                .andExpect(jsonPath("$.detail").value(expectedDetail));
    }
    static Stream<Arguments> serviceExceptions() {
        return Stream.of(
                Arguments.of(new ValidationException("Invalid order"), 400, "Invalid order"),
                Arguments.of(new NotFoundException("Order not found"), 404, "Order not found"),
                Arguments.of(new ConflictException("Order conflict"), 409, "Order conflict")
        );
    }

    private static Order sampleOrder() {
        return new Order(42L, 10L, 5L,
                List.of(new OrderItem(200L, "Шаурма классическая", 2,
                new BigDecimal("250.00")),
                new OrderItem(300L,"Бургер", 3,
                new BigDecimal("180"))),"Без лука",
                Instant.parse("2026-12-08T03:00:00Z"));
    }
}
