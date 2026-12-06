package com.parkease.parkease_backend.api.dto;

import com.parkease.parkease_backend.domain.entities.ParkingSlot;

public record SlotResponse(String slotId, int floorLevel, String vehicleType) {

    public static SlotResponse from(ParkingSlot slot) {
        return new SlotResponse(slot.getSlotId(), slot.getFloorLevel(), slot.getVehicleType().name());
    }
}
