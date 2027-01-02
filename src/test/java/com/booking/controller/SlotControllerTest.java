package com.booking.controller;

import com.booking.domain.exception.NotFoundException;
import com.booking.service.AvailableSlotView;
import com.booking.service.TimeSlotService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SlotController.class)
class SlotControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TimeSlotService timeSlotService;

    @Test
    void getAvailableSlots_returns200WithFullBody() throws Exception {
        // given
        LocalDate date = LocalDate.of(2026, 12, 8);

        when(timeSlotService.findAvailableSlots(1L, date)).thenReturn(List.of(
                new AvailableSlotView(
                        10L,
                        OffsetDateTime.parse("2026-12-08T10:00:00+03:00"),
                        OffsetDateTime.parse("2026-12-08T11:00:00+03:00"), 5),
                new AvailableSlotView(
                        20L,
                        OffsetDateTime.parse("2026-12-08T12:00:00+03:00"),
                        OffsetDateTime.parse("2026-12-08T13:30:00+03:00"), 3)
        ));

        // when / then
        mockMvc.perform(get("/api/v1/slots")
                        .param("kitchenId", "1")
                        .param("date", "2026-12-08"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))

                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].startTime").value("2026-12-08T10:00:00+03:00"))
                .andExpect(jsonPath("$[0].endTime").value("2026-12-08T11:00:00+03:00"))
                .andExpect(jsonPath("$[0].availableCapacity").value(5))

                .andExpect(jsonPath("$[1].id").value(20))
                .andExpect(jsonPath("$[1].startTime").value("2026-12-08T12:00:00+03:00"))
                .andExpect(jsonPath("$[1].endTime").value("2026-12-08T13:30:00+03:00"))
                .andExpect(jsonPath("$[1].availableCapacity").value(3));

        verify(timeSlotService).findAvailableSlots(1L, date);
    }

    @Test
    void getAvailableSlots_returns200WithArrayWhenNoSlotsAvailable() throws Exception {
        // given
        LocalDate date = LocalDate.of(2026, 12, 8);
        when(timeSlotService.findAvailableSlots(1L, date)).thenReturn(List.of());

        // when / then
        mockMvc.perform(get("/api/v1/slots")
                .param("kitchenId", "1").param("date", "2026-12-08"))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        verify(timeSlotService).findAvailableSlots(1L, date);
    }

    @Test
    void getAvailableSlots_withoutKitchenId_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/slots")
                        .param("date", "2026-12-08"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(timeSlotService);
    }

    @Test
    void getAvailableSlots_withoutDate_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/slots")
                        .param("kitchenId", "1"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(timeSlotService);
    }

    @Test
    void getAvailableSlots_withInvalidDate_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/slots")
                .param("kitchenId", "1").param("date", "2026-13-45"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(timeSlotService);
    }

    @Test
    void getAvailableSlots_withNonNumericKitchenId_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/slots")
                        .param("kitchenId", "abc").param("date", "2026-12-08"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(timeSlotService);
    }

    @Test
    void getAvailableSlots_whenKitchenNotFound_returns404() throws Exception {
        // given
        when(timeSlotService.findAvailableSlots(999L, LocalDate.of(2026,12,8)))
                .thenThrow(new NotFoundException("Кухня не найдена"));

        // when / then
        mockMvc.perform(get("/api/v1/slots")
                .param("kitchenId", "999").param("date", "2026-12-08"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Кухня не найдена"));
        verify(timeSlotService).findAvailableSlots(999L, LocalDate.of(2026,12,8));
    }
}