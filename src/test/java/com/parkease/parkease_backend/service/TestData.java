package com.parkease.parkease_backend.service;

import com.parkease.parkease_backend.domain.entities.ParkingLot;
import com.parkease.parkease_backend.domain.entities.ParkingSlot;
import com.parkease.parkease_backend.domain.entities.Reservation;
import com.parkease.parkease_backend.domain.enums.VehicleType;

import java.time.LocalDateTime;

class TestData {

    static Reservation completedReservation(String customerId, LocalDateTime start, LocalDateTime end,
                                            VehicleType type) {
        ParkingLot lot = new ParkingLot("LOT-TEST", "Test", "Jakarta");
        ParkingSlot slot = lot.addSlot("A-01", type, 0);

        Reservation reservation = new Reservation(slot, "B 1234 XYZ", customerId, start, end);
        reservation.checkIn(start);
        reservation.checkOut(end);
        return reservation;
    }
}
