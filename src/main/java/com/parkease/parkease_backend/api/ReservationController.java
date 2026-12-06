package com.parkease.parkease_backend.api;

import com.parkease.parkease_backend.api.dto.CancelRequest;
import com.parkease.parkease_backend.api.dto.CheckInRequest;
import com.parkease.parkease_backend.api.dto.CheckOutRequest;
import com.parkease.parkease_backend.api.dto.CheckOutResponse;
import com.parkease.parkease_backend.api.dto.ExtendRequest;
import com.parkease.parkease_backend.api.dto.InvoiceResponse;
import com.parkease.parkease_backend.api.dto.ReservationRequest;
import com.parkease.parkease_backend.api.dto.ReservationResponse;
import com.parkease.parkease_backend.domain.entities.ParkingInvoice;
import com.parkease.parkease_backend.domain.entities.Reservation;
import com.parkease.parkease_backend.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse create(@Valid @RequestBody ReservationRequest request) {
        Reservation reservation = reservationService.createReservation(request);
        return ReservationResponse.from(reservation);
    }

    @PostMapping("/{reservationId}/check-in")
    public ReservationResponse checkIn(@PathVariable String reservationId,
                                       @Valid @RequestBody CheckInRequest request) {
        Reservation reservation = reservationService.checkIn(reservationId, request.actualStartTime());
        return ReservationResponse.from(reservation);
    }

    @PostMapping("/{reservationId}/check-out")
    public CheckOutResponse checkOut(@PathVariable String reservationId,
                                     @Valid @RequestBody CheckOutRequest request) {
        Reservation reservation = reservationService.checkOut(reservationId, request.actualEndTime());
        ParkingInvoice invoice = reservationService.getInvoice(reservationId);
        return new CheckOutResponse(ReservationResponse.from(reservation), InvoiceResponse.from(invoice));
    }

    @DeleteMapping("/{reservationId}")
    public ReservationResponse cancel(@PathVariable String reservationId,
                                      @RequestBody(required = false) CancelRequest request) {
        String reason = null;
        if (request != null) {
            reason = request.reason();
        }
        Reservation reservation = reservationService.cancelReservation(reservationId, reason);
        return ReservationResponse.from(reservation);
    }

    @PutMapping("/{reservationId}/extend")
    public ReservationResponse extend(@PathVariable String reservationId,
                                      @Valid @RequestBody ExtendRequest request) {
        Reservation reservation = reservationService.extendReservation(reservationId, request.newEndTime());
        return ReservationResponse.from(reservation);
    }
}
