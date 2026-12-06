package com.parkease.parkease_backend.service;

import com.parkease.parkease_backend.api.dto.ReservationRequest;
import com.parkease.parkease_backend.domain.entities.ParkingInvoice;
import com.parkease.parkease_backend.domain.entities.ParkingSlot;
import com.parkease.parkease_backend.domain.entities.Reservation;
import com.parkease.parkease_backend.domain.enums.VehicleType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservationService {

    Optional<ParkingSlot> findAvailableSlot(String lotId, VehicleType vehicleType,
                                            LocalDateTime startTime, LocalDateTime endTime);

    List<ParkingSlot> findAvailableSlots(String lotId, VehicleType vehicleType,
                                         LocalDateTime startTime, LocalDateTime endTime);

    Reservation createReservation(ReservationRequest request);

    Reservation checkIn(String reservationId, LocalDateTime actualStartTime);

    Reservation checkOut(String reservationId, LocalDateTime actualEndTime);

    Reservation cancelReservation(String reservationId, String reason);

    Reservation extendReservation(String reservationId, LocalDateTime newEndTime);

    ParkingInvoice getInvoice(String reservationId);
}
