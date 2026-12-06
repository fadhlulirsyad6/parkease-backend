package com.parkease.parkease_backend.domain.entities;

import com.parkease.parkease_backend.domain.ParkingSlotId;
import com.parkease.parkease_backend.domain.enums.SlotStatus;
import com.parkease.parkease_backend.domain.enums.VehicleType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ParkingSlot {

    @EmbeddedId
    private ParkingSlotId id;

    @MapsId("lotId")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "lot_id")
    private ParkingLot lot;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleType vehicleType;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SlotStatus status = SlotStatus.AVAILABLE;

    private int floorLevel;

    ParkingSlot(ParkingLot lot, String slotId, VehicleType vehicleType, int floorLevel) {
        this.lot = lot;
        this.id = new ParkingSlotId(lot.getLotId(), slotId);
        this.vehicleType = vehicleType;
        this.floorLevel = floorLevel;
    }

    public String getSlotId() {
        return id.getSlotId();
    }
}
