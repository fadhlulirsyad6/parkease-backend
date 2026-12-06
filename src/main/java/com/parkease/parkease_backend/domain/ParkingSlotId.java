package com.parkease.parkease_backend.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@EqualsAndHashCode
public class ParkingSlotId implements Serializable {

    @Column(name = "lot_id", length = 12)
    private String lotId;

    @Column(name = "slot_id", length = 10)
    private String slotId;
}
