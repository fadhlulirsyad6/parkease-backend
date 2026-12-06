package com.parkease.parkease_backend.service;

import com.parkease.parkease_backend.api.dto.ReservationRequest;
import com.parkease.parkease_backend.domain.ParkingSlotId;
import com.parkease.parkease_backend.domain.entities.ParkingInvoice;
import com.parkease.parkease_backend.domain.entities.ParkingLot;
import com.parkease.parkease_backend.domain.entities.ParkingSlot;
import com.parkease.parkease_backend.domain.entities.Reservation;
import com.parkease.parkease_backend.domain.enums.ReservationStatus;
import com.parkease.parkease_backend.domain.enums.SlotStatus;
import com.parkease.parkease_backend.domain.enums.VehicleType;
import com.parkease.parkease_backend.exception.ConflictException;
import com.parkease.parkease_backend.repository.ParkingLotRepository;
import com.parkease.parkease_backend.repository.ParkingSlotRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ReservationServiceTest {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private ParkingLotRepository lotRepository;

    @Autowired
    private ParkingSlotRepository slotRepository;

    private static int lotCounter = 0;

    private final LocalDateTime nine = LocalDateTime.of(2024, 3, 15, 9, 0);

    // tiap test bikin lot baru biar datanya ga ketuker
    private String createLotWithCarSlots(int count) {
        String lotId = "LOT-SVC" + (++lotCounter);
        ParkingLot lot = new ParkingLot(lotId, "Test Lot", "Jakarta");
        for (int i = 1; i <= count; i++) {
            lot.addSlot("A-0" + i, VehicleType.CAR, 0);
        }
        lotRepository.save(lot);
        return lotId;
    }

    private ReservationRequest request(String lotId, String customerId, LocalDateTime start, LocalDateTime end) {
        return new ReservationRequest(lotId, VehicleType.CAR, "B 1234 XYZ", customerId, start, end);
    }

    private SlotStatus slotStatus(String lotId, String slotId) {
        return slotRepository.findById(new ParkingSlotId(lotId, slotId)).orElseThrow().getStatus();
    }

    @Test
    void createReservation_success_slotBecomesReserved() {
        String lotId = createLotWithCarSlots(1);

        Reservation reservation = reservationService.createReservation(
                request(lotId, "CUST-001", nine, nine.plusHours(4)));

        assertNotNull(reservation.getReservationId());
        assertEquals(ReservationStatus.PENDING, reservation.getStatus());
        assertEquals("A-01", reservation.getSlotId());
        assertEquals(SlotStatus.RESERVED, slotStatus(lotId, "A-01"));
    }

    @Test
    void createReservation_overlappingWindowOnSameSlot_throwsConflict() {
        String lotId = createLotWithCarSlots(1);
        reservationService.createReservation(request(lotId, "CUST-001", nine, nine.plusHours(4)));

        assertThrows(ConflictException.class, () -> reservationService.createReservation(
                request(lotId, "CUST-002", nine.plusHours(2), nine.plusHours(6))));
    }

    @Test
    void createReservation_backToBackWindows_bothSucceedOnSameSlot() {
        String lotId = createLotWithCarSlots(1);

        Reservation first = reservationService.createReservation(request(lotId, "CUST-001", nine, nine.plusHours(2)));
        Reservation second = reservationService.createReservation(
                request(lotId, "CUST-002", nine.plusHours(2), nine.plusHours(4)));

        assertEquals(first.getSlotId(), second.getSlotId());
    }

    @Test
    void findAvailableSlot_prefersLowestFloorThenLowestSlotId() {
        String lotId = "LOT-SVC" + (++lotCounter);
        ParkingLot lot = new ParkingLot(lotId, "Test Lot", "Jakarta");
        lot.addSlot("A-01", VehicleType.CAR, 1);
        lot.addSlot("C-01", VehicleType.CAR, 0);
        lot.addSlot("B-01", VehicleType.CAR, 0);
        lot.addSlot("A-02", VehicleType.MOTORCYCLE, 0);
        lotRepository.save(lot);

        Optional<ParkingSlot> best = reservationService.findAvailableSlot(lotId, VehicleType.CAR, nine, nine.plusHours(1));
        assertEquals("B-01", best.orElseThrow().getSlotId());

        // B-01 udah kepake, harusnya dapet C-01
        reservationService.createReservation(request(lotId, "CUST-001", nine, nine.plusHours(1)));
        best = reservationService.findAvailableSlot(lotId, VehicleType.CAR, nine, nine.plusHours(1));
        assertEquals("C-01", best.orElseThrow().getSlotId());
    }

    @Test
    void concurrentReservations_forLastSlot_onlyOneSucceeds() throws Exception {
        String lotId = createLotWithCarSlots(1);
        int users = 5;

        List<Callable<Boolean>> tasks = new ArrayList<>();
        for (int i = 0; i < users; i++) {
            String customerId = "CUST-" + i;
            tasks.add(() -> {
                try {
                    reservationService.createReservation(request(lotId, customerId, nine, nine.plusHours(2)));
                    return true;
                } catch (ConflictException e) {
                    return false;
                }
            });
        }

        ExecutorService pool = Executors.newFixedThreadPool(users);
        int success = 0;
        for (Future<Boolean> result : pool.invokeAll(tasks)) {
            if (result.get()) {
                success++;
            }
        }
        pool.shutdown();

        assertEquals(1, success);
    }

    @Test
    void checkIn_moreThan30MinutesLate_becomesNoShow() {
        String lotId = createLotWithCarSlots(1);
        Reservation reservation = reservationService.createReservation(request(lotId, "CUST-001", nine, nine.plusHours(2)));

        Reservation result = reservationService.checkIn(reservation.getReservationId(), nine.plusMinutes(31));

        assertEquals(ReservationStatus.NO_SHOW, result.getStatus());
        assertNull(result.getActualStartTime());
        assertEquals(SlotStatus.AVAILABLE, slotStatus(lotId, "A-01"));
    }

    @Test
    void checkOut_completesReservationAndGeneratesInvoice() {
        String lotId = createLotWithCarSlots(1);
        Reservation reservation = reservationService.createReservation(request(lotId, "CUST-001", nine, nine.plusHours(4)));
        reservationService.checkIn(reservation.getReservationId(), nine);

        Reservation result = reservationService.checkOut(reservation.getReservationId(), nine.plusHours(3).plusMinutes(45));

        assertEquals(ReservationStatus.COMPLETED, result.getStatus());
        assertEquals(SlotStatus.AVAILABLE, slotStatus(lotId, "A-01"));
        ParkingInvoice invoice = reservationService.getInvoice(reservation.getReservationId());
        assertEquals(new BigDecimal("17500.00"), invoice.getTotalAmount());
    }

    @Test
    void cancel_pendingReservation_slotReturnsToAvailable() {
        String lotId = createLotWithCarSlots(1);
        Reservation reservation = reservationService.createReservation(request(lotId, "CUST-001", nine, nine.plusHours(2)));

        Reservation result = reservationService.cancelReservation(reservation.getReservationId(), "change of plans");

        assertEquals(ReservationStatus.CANCELLED, result.getStatus());
        assertEquals("change of plans", result.getCancelReason());
        assertEquals(SlotStatus.AVAILABLE, slotStatus(lotId, "A-01"));
    }

    @Test
    void cancel_lessThan30MinutesBeforeStart_isLateCancellation() {
        String lotId = createLotWithCarSlots(1);
        LocalDateTime start = LocalDateTime.now().plusMinutes(10);
        Reservation reservation = reservationService.createReservation(request(lotId, "CUST-001", start, start.plusHours(1)));

        Reservation result = reservationService.cancelReservation(reservation.getReservationId(), "late");

        assertTrue(result.isLateCancellation());
    }

    @Test
    void extend_intoWindowBookedByAnotherCustomer_throwsConflict() {
        String lotId = createLotWithCarSlots(1);
        Reservation mine = reservationService.createReservation(request(lotId, "CUST-001", nine, nine.plusHours(2)));
        reservationService.checkIn(mine.getReservationId(), nine);
        // orang lain booking slot yg sama abis jam saya
        reservationService.createReservation(request(lotId, "CUST-002", nine.plusHours(2), nine.plusHours(4)));

        assertThrows(ConflictException.class,
                () -> reservationService.extendReservation(mine.getReservationId(), nine.plusHours(3)));
    }
}
