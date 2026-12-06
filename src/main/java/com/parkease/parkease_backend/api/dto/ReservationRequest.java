package com.parkease.parkease_backend.api.dto;

import com.parkease.parkease_backend.domain.enums.VehicleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDateTime;

public record ReservationRequest(
        @NotBlank
        @Pattern(regexp = "LOT-[A-Z0-9]{3,8}", message = "must match pattern LOT-[A-Z0-9]{3,8}")
        String lotId,

        @NotNull
        VehicleType vehicleType,

        @NotBlank
        String licensePlate,

        @NotBlank
        String customerId,

        @NotNull
        LocalDateTime plannedStartTime,

        @NotNull
        LocalDateTime plannedEndTime
) {
}
