package com.parkease.parkease_backend.domain.entities;

import com.parkease.parkease_backend.domain.enums.ReservationStatus;
import com.parkease.parkease_backend.domain.enums.VehicleType;
import com.parkease.parkease_backend.exception.BusinessRuleException;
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
    private String reservationId = "RES-" + UUID.randomUUID();

    @ManyToOne(optional = false)
    @JoinColumns({
            @JoinColumn(name = "lot_id", referencedColumnName = "lot_id"),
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

    private boolean lateCancellation;
    private String cancelReason;

    @Version
    private Long version; // biar 2 request ga bisa ngubah reservasi yg sama barengan

    public Reservation(ParkingSlot slot, String licensePlate, String customerId,
                       LocalDateTime plannedStartTime, LocalDateTime plannedEndTime) {
        this.slot = slot;
        this.vehicleType = slot.getVehicleType();
        this.licensePlate = licensePlate;
        this.customerId = customerId;
        this.plannedStartTime = plannedStartTime;
        this.plannedEndTime = plannedEndTime;
    }

    public String getLotId() {
        return slot.getId().getLotId();
    }

    public String getSlotId() {
        return slot.getSlotId();
    }

    public void checkIn(LocalDateTime time) {
        if (status != ReservationStatus.PENDING) {
            throw new BusinessRuleException("Only PENDING reservations can be checked in");
        }
        this.actualStartTime = time;
        this.status = ReservationStatus.ACTIVE;
    }

    public void checkOut(LocalDateTime time) {
        if (status != ReservationStatus.ACTIVE) {
            throw new BusinessRuleException("Only ACTIVE reservations can be checked out");
        }
        if (!time.isAfter(actualStartTime)) {
            throw new BusinessRuleException("actualEndTime must be after actualStartTime");
        }
        this.actualEndTime = time;
        this.status = ReservationStatus.COMPLETED;
    }

    public void cancel(String reason, boolean late) {
        if (!status.isOpen()) {
            throw new BusinessRuleException("Only PENDING or ACTIVE reservations can be cancelled");
        }
        this.status = ReservationStatus.CANCELLED;
        this.cancelReason = reason;
        this.lateCancellation = late;
    }

    public void markNoShow() {
        if (status != ReservationStatus.PENDING) {
            throw new BusinessRuleException("Only PENDING reservations can become NO_SHOW");
        }
        this.status = ReservationStatus.NO_SHOW;
    }

    public void extend(LocalDateTime newEndTime) {
        if (status != ReservationStatus.ACTIVE) {
            throw new BusinessRuleException("Only ACTIVE reservations can be extended");
        }
        if (!newEndTime.isAfter(plannedEndTime)) {
            throw new BusinessRuleException("newEndTime must be after the current plannedEndTime");
        }
        this.plannedEndTime = newEndTime;
    }
}
