package com.parkease.parkease_backend.api;

import com.parkease.parkease_backend.api.dto.SlotResponse;
import com.parkease.parkease_backend.domain.entities.ParkingSlot;
import com.parkease.parkease_backend.domain.enums.VehicleType;
import com.parkease.parkease_backend.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/lots")
@RequiredArgsConstructor
public class LotController {

    private final ReservationService reservationService;

    @GetMapping("/{lotId}/availability")
    public List<SlotResponse> availability(
            @PathVariable String lotId,
            @RequestParam VehicleType vehicleType,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {

        List<ParkingSlot> slots = reservationService.findAvailableSlots(lotId, vehicleType, startTime, endTime);
        List<SlotResponse> result = new ArrayList<>();
        for (ParkingSlot slot : slots) {
            result.add(SlotResponse.from(slot));
        }
        return result;
    }
}
