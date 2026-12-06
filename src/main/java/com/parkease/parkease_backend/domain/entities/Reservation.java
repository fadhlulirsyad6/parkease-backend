package com.parkease.parkease_backend.domain.entities;

import com.parkease.parkease_backend.domain.enums.ReservationStatus;
import com.parkease.parkease_backend.domain.enums.VehicleType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Reservation {

    @Id
    private final String reservationId = UUID.randomUUID().toString();

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumns({
            @JoinColumn(name = "lot_id",  referencedColumnName = "lot_id"),
            @JoinColumn(name = "slot_id", referencedColumnName = "slot_id")
    })
    private ParkingSlot slot;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleType vehicleType;

    @Column(nullable = false)
    private String licensePlate;

    @Column(nullable = false)
    private String customerId;

    @Column(nullable = false)
    private LocalDateTime plannedStartTime;

    @Column(nullable = false)
    private LocalDateTime plannedEndTime;

    private LocalDateTime actualStartTime;
    private LocalDateTime actualEndTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status = ReservationStatus.PENDING;

    @Version
    private Long version;                    // optimistic locking

    public Reservation(ParkingSlot slot, String licensePlate, String customerId,
                       LocalDateTime plannedStartTime, LocalDateTime plannedEndTime) {
        this.slot = slot;
        this.vehicleType = slot.getVehicleType();
        this.licensePlate = licensePlate;
        this.customerId = customerId;
        this.plannedStartTime = plannedStartTime;
        this.plannedEndTime = plannedEndTime;
    }

    public void checkIn(LocalDateTime now) {
        if (status != ReservationStatus.PENDING)
            throw new IllegalStateException("Hanya reservasi PENDING yang bisa check-in");
        this.actualStartTime = now;
        this.status = ReservationStatus.ACTIVE;
    }

    public void checkOut(LocalDateTime now) {
        if (status != ReservationStatus.ACTIVE)
            throw new IllegalStateException("Hanya reservasi ACTIVE yang bisa check-out");
        this.actualEndTime = now;
        this.status = ReservationStatus.COMPLETED;
    }

    public void cancel() {
        if (status != ReservationStatus.PENDING)
            throw new IllegalStateException("Hanya reservasi PENDING yang bisa dibatalkan");
        this.status = ReservationStatus.CANCELLED;
    }

    public void markNoShow() {
        if (status != ReservationStatus.PENDING)
            throw new IllegalStateException("Hanya reservasi PENDING yang bisa NO_SHOW");
        this.status = ReservationStatus.NO_SHOW;
    }
}
