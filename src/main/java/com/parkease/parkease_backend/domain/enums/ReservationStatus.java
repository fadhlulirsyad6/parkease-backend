package com.parkease.parkease_backend.domain.enums;

import java.util.List;

public enum ReservationStatus {
    PENDING,
    ACTIVE,
    COMPLETED,
    CANCELLED,
    NO_SHOW;

    // yg masih "megang" slot
    public boolean isOpen() {
        return this == PENDING || this == ACTIVE;
    }

    public static List<ReservationStatus> openStatuses() {
        return List.of(PENDING, ACTIVE);
    }
}
