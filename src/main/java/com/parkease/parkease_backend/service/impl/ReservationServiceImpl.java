package com.parkease.parkease_backend.service.impl;

import com.parkease.parkease_backend.domain.entities.ParkingSlot;
import com.parkease.parkease_backend.domain.enums.VehicleType;
import com.parkease.parkease_backend.repository.ParkingSlotRepository;
import com.parkease.parkease_backend.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ParkingSlotRepository parkingSlotRepository;

    @Override
    public Optional<ParkingSlot> findAvailableSlot(String lotId, VehicleType vehicleType, LocalDateTime startTime, LocalDateTime endTime) {

        List<ParkingSlot> slots = parkingSlotRepository.findByLotId(lotId);
        return slots.stream().filter(slot -> slot.getVehicleType() == vehicleType).findFirst();
    }
}
