package com.booking;

import com.booking.config.FixedClockTestConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Import(FixedClockTestConfig.class)
class OrderFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void slotsToOrderToGetOrder() throws Exception {
        // 1. Получаем доступные слоты
        String slotsResponse = mockMvc.perform(get("/api/v1/slots")
                        .param("kitchenId", "1")
                        .param("date", "2026-12-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andReturn()
                .getResponse()
                .getContentAsString();

        // 2. Создаём заказ
        String orderResponse = mockMvc.perform(post("/api/v1/orders")
                        .contentType("application/json")
                        .content("""
                                {
                                  "clientId": 1,
                                  "timeSlotId": 1,
                                  "items": [
                                    {
                                      "dishId": 1,
                                      "quantity": 2
                                    }
                                  ],
                                  "comment": "Интеграционный тест"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.timeSlotId").value(1))
                .andExpect(jsonPath("$.status").value("ACCEPTED"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        // 3. Проверяем, что заказ доступен по ID
        // ID первого заказа в новом in-memory контексте — 1
        mockMvc.perform(get("/api/v1/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timeSlotId").value(1))
                .andExpect(jsonPath("$.status").value("ACCEPTED"))
                .andExpect(jsonPath("$.comment").value("Интеграционный тест"))
                .andExpect(jsonPath("$.items[0].dishId").value(1))
                .andExpect(jsonPath("$.items[0].quantity").value(2));
    }
}
