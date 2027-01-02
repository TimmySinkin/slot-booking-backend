package com.booking.controller;

import com.booking.service.AvailableSlotView;
import com.booking.service.TimeSlotService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
public class SlotController {
    private final TimeSlotService timeSlotService;
    public SlotController(TimeSlotService timeSlotService) {
        this.timeSlotService = timeSlotService;
    }
    @GetMapping("/api/v1/slots")
    public List<AvailableSlotView> getAvailableSlots(@RequestParam Long kitchenId, @RequestParam LocalDate date) {
        return timeSlotService.findAvailableSlots(kitchenId, date);
    }
}
