package com.parkease.parkease_backend.api.dto;

import com.parkease.parkease_backend.domain.entities.Reservation;

import java.time.LocalDateTime;

public record ReservationResponse(
        String reservationId,
        String lotId,
        String slotId,
        int floorLevel,
        String vehicleType,
        String licensePlate,
        String customerId,
        String status,
        LocalDateTime plannedStartTime,
        LocalDateTime plannedEndTime,
        LocalDateTime actualStartTime,
        LocalDateTime actualEndTime,
        boolean lateCancellation,
        String cancelReason
) {

    public static ReservationResponse from(Reservation r) {
        return new ReservationResponse(
                r.getReservationId(),
                r.getLotId(),
                r.getSlotId(),
                r.getSlot().getFloorLevel(),
                r.getVehicleType().name(),
                r.getLicensePlate(),
                r.getCustomerId(),
                r.getStatus().name(),
                r.getPlannedStartTime(),
                r.getPlannedEndTime(),
                r.getActualStartTime(),
                r.getActualEndTime(),
                r.isLateCancellation(),
                r.getCancelReason()
        );
    }
}
