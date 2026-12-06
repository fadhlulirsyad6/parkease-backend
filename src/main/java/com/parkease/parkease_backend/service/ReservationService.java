package com.parkease.parkease_backend.service;

import com.parkease.parkease_backend.domain.entities.ParkingSlot;
import com.parkease.parkease_backend.domain.enums.VehicleType;

import java.time.LocalDateTime;
import java.util.Optional;

public interface ReservationService {

    // Find the best available slot for a vehicle type and time window
    Optional<ParkingSlot> findAvailableSlot(
            String lotId,
            VehicleType vehicleType,
            LocalDateTime startTime,
            LocalDateTime endTime
    );

}
