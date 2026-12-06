package com.parkease.parkease_backend.domain.entities;

import com.parkease.parkease_backend.domain.OperatingHours;
import com.parkease.parkease_backend.domain.enums.VehicleType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Pattern;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ParkingLot {

    @Id
    @Pattern(regexp = "^LOT-[A-Z0-9]{3,8}$")
    private String lotId;

    @NotBlank
    private String name;

    @NotBlank
    private String location;

    @OneToMany(mappedBy = "lot", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ParkingSlot> slots = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "lot_operating_hours",
            joinColumns = @JoinColumn(name = "lot_id"))
    @MapKeyColumn(name = "day_of_week")
    @MapKeyEnumerated(EnumType.STRING)
    private Map<DayOfWeek, OperatingHours> operatingHours  = new EnumMap<>(DayOfWeek.class);

    public ParkingLot(String lotId, String name, String location) {
        this.lotId = lotId;
        this.name = name;
        this.location = location;
    }

    public Map<VehicleType, List<ParkingSlot>> getSlotsByType() {
        Map<VehicleType, List<ParkingSlot>> result = new EnumMap<>(VehicleType.class);
        for (ParkingSlot slot : slots) {
            result.computeIfAbsent(slot.getVehicleType(), type -> new ArrayList<>()).add(slot);
        }
        return result;
    }

    public ParkingSlot addSlot(String slotId, VehicleType type, int floorLevel) {
        ParkingSlot slot = new ParkingSlot(this, slotId, type, floorLevel);
        slots.add(slot);
        return slot;
    }

    public void setOperatingHours(DayOfWeek day, OperatingHours hours) {
        operatingHours.put(day, hours);
    }
}
