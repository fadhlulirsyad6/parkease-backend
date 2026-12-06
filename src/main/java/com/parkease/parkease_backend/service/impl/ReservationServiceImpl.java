package com.parkease.parkease_backend.service.impl;

import com.parkease.parkease_backend.api.dto.ReservationRequest;
import com.parkease.parkease_backend.domain.entities.ParkingInvoice;
import com.parkease.parkease_backend.domain.entities.ParkingSlot;
import com.parkease.parkease_backend.domain.entities.RateCard;
import com.parkease.parkease_backend.domain.entities.Reservation;
import com.parkease.parkease_backend.domain.enums.ReservationStatus;
import com.parkease.parkease_backend.domain.enums.SlotStatus;
import com.parkease.parkease_backend.domain.enums.VehicleType;
import com.parkease.parkease_backend.exception.BusinessRuleException;
import com.parkease.parkease_backend.exception.ConflictException;
import com.parkease.parkease_backend.exception.NotFoundException;
import com.parkease.parkease_backend.repository.ParkingInvoiceRepository;
import com.parkease.parkease_backend.repository.ParkingLotRepository;
import com.parkease.parkease_backend.repository.ParkingSlotRepository;
import com.parkease.parkease_backend.repository.RateCardRepository;
import com.parkease.parkease_backend.repository.ReservationRepository;
import com.parkease.parkease_backend.service.BillingService;
import com.parkease.parkease_backend.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private static final int CHECK_IN_WINDOW_MINUTES = 30;
    private static final int LATE_CANCEL_MINUTES = 30;

    private final ParkingLotRepository lotRepository;
    private final ParkingSlotRepository slotRepository;
    private final ReservationRepository reservationRepository;
    private final RateCardRepository rateCardRepository;
    private final ParkingInvoiceRepository invoiceRepository;
    private final BillingService billingService;

    @Override
    @Transactional(readOnly = true)
    public Optional<ParkingSlot> findAvailableSlot(String lotId, VehicleType vehicleType,
                                                   LocalDateTime startTime, LocalDateTime endTime) {
        List<ParkingSlot> free = findAvailableSlots(lotId, vehicleType, startTime, endTime);
        if (free.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(free.getFirst());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ParkingSlot> findAvailableSlots(String lotId, VehicleType vehicleType,
                                                LocalDateTime startTime, LocalDateTime endTime) {
        checkLotExists(lotId);
        checkTimeWindow(startTime, endTime);
        List<ParkingSlot> slots = slotRepository.findByLotAndType(lotId, vehicleType);
        return filterFreeSlots(slots, startTime, endTime);
    }

    @Override
    @Transactional
    public Reservation createReservation(ReservationRequest request) {
        checkLotExists(request.lotId());
        checkTimeWindow(request.plannedStartTime(), request.plannedEndTime());

        // lock dulu semua slot tipe ini, request lain yg barengan harus nunggu. biar ga double booking
        List<ParkingSlot> slots = slotRepository.findByLotAndTypeForUpdate(request.lotId(), request.vehicleType());
        List<ParkingSlot> free = filterFreeSlots(slots, request.plannedStartTime(), request.plannedEndTime());
        if (free.isEmpty()) {
            throw new ConflictException("No " + request.vehicleType() + " slot available in " + request.lotId()
                    + " between " + request.plannedStartTime() + " and " + request.plannedEndTime());
        }

        ParkingSlot slot = free.get(0); // udah urut dari query
        Reservation reservation = new Reservation(slot, request.licensePlate(), request.customerId(),
                request.plannedStartTime(), request.plannedEndTime());
        reservationRepository.save(reservation);
        updateSlotStatus(slot);
        return reservation;
    }

    @Override
    @Transactional
    public Reservation checkIn(String reservationId, LocalDateTime actualStartTime) {
        Reservation reservation = getReservation(reservationId);
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new BusinessRuleException("Only PENDING reservations can be checked in, current status is "
                    + reservation.getStatus());
        }

        LocalDateTime planned = reservation.getPlannedStartTime();
        if (actualStartTime.isBefore(planned.minusMinutes(CHECK_IN_WINDOW_MINUTES))) {
            throw new BusinessRuleException("Too early: check-in opens " + CHECK_IN_WINDOW_MINUTES
                    + " minutes before plannedStartTime");
        }

        if (actualStartTime.isAfter(planned.plusMinutes(CHECK_IN_WINDOW_MINUTES))) {
            // telat > 30 menit, anggap no show
            reservation.markNoShow();
        } else {
            reservation.checkIn(actualStartTime);
        }

        reservationRepository.save(reservation);
        updateSlotStatus(reservation.getSlot());
        return reservation;
    }

    @Override
    @Transactional
    public Reservation checkOut(String reservationId, LocalDateTime actualEndTime) {
        Reservation reservation = getReservation(reservationId);
        reservation.checkOut(actualEndTime);

        RateCard rateCard = rateCardRepository.findByVehicleType(reservation.getVehicleType())
                .orElseThrow(() -> new NotFoundException("No rate card for " + reservation.getVehicleType()));
        ParkingInvoice invoice = billingService.generateInvoice(reservation, rateCard);
        invoiceRepository.save(invoice);

        reservationRepository.save(reservation);
        updateSlotStatus(reservation.getSlot());
        return reservation;
    }

    @Override
    @Transactional
    public Reservation cancelReservation(String reservationId, String reason) {
        Reservation reservation = getReservation(reservationId);

        LocalDateTime lateLimit = reservation.getPlannedStartTime().minusMinutes(LATE_CANCEL_MINUTES);
        boolean late = LocalDateTime.now().isAfter(lateLimit);

        reservation.cancel(reason, late);
        reservationRepository.save(reservation);
        updateSlotStatus(reservation.getSlot());
        return reservation;
    }

    @Override
    @Transactional
    public Reservation extendReservation(String reservationId, LocalDateTime newEndTime) {
        Reservation reservation = getReservation(reservationId);

        // lock slot dulu baru cek bentrok
        ParkingSlot slot = slotRepository.findByIdForUpdate(reservation.getSlot().getId())
                .orElseThrow(() -> new NotFoundException("Slot not found"));

        if (hasConflict(slot, reservation.getPlannedStartTime(), newEndTime, reservation.getReservationId())) {
            throw new ConflictException("Slot " + slot.getSlotId() + " is already booked before " + newEndTime);
        }

        reservation.extend(newEndTime);
        return reservationRepository.save(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public ParkingInvoice getInvoice(String reservationId) {
        return invoiceRepository.findByReservationId(reservationId)
                .orElseThrow(() -> new NotFoundException("No invoice found for reservation " + reservationId));
    }

    private Reservation getReservation(String reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new NotFoundException("Reservation " + reservationId + " not found"));
    }

    private void checkLotExists(String lotId) {
        if (!lotRepository.existsById(lotId)) {
            throw new NotFoundException("Parking lot " + lotId + " not found");
        }
    }

    private void checkTimeWindow(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new BusinessRuleException("End time must be after start time");
        }
    }

    private List<ParkingSlot> filterFreeSlots(List<ParkingSlot> slots, LocalDateTime start, LocalDateTime end) {
        List<ParkingSlot> result = new ArrayList<>();
        for (ParkingSlot slot : slots) {
            if (slot.getStatus() == SlotStatus.MAINTENANCE) {
                continue;
            }
            if (!hasConflict(slot, start, end, null)) {
                result.add(slot);
            }
        }
        return result;
    }

    // ignoreId buat extend, biar ga dianggap bentrok sama reservasinya sendiri
    private boolean hasConflict(ParkingSlot slot, LocalDateTime start, LocalDateTime end, String ignoreId) {
        List<Reservation> overlapping = reservationRepository.findOverlapping(
                slot, ReservationStatus.openStatuses(), start, end);
        for (Reservation other : overlapping) {
            if (!other.getReservationId().equals(ignoreId)) {
                return true;
            }
        }
        return false;
    }

    private void updateSlotStatus(ParkingSlot slot) {
        if (slot.getStatus() == SlotStatus.MAINTENANCE) {
            return;
        }
        if (reservationRepository.existsBySlotAndStatus(slot, ReservationStatus.ACTIVE)) {
            slot.setStatus(SlotStatus.OCCUPIED);
        } else if (reservationRepository.existsBySlotAndStatus(slot, ReservationStatus.PENDING)) {
            slot.setStatus(SlotStatus.RESERVED);
        } else {
            slot.setStatus(SlotStatus.AVAILABLE);
        }
        slotRepository.save(slot);
    }
}
