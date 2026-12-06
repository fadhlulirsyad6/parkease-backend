package com.parkease.parkease_backend.domain;

import jakarta.persistence.Embeddable;
import lombok.*;

import java.time.LocalTime;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
@AllArgsConstructor
public class OperatingHours {
    private LocalTime openTime;
    private LocalTime closeTime;

    public boolean isOpenAt(LocalTime time) {
        return !time.isBefore(openTime) && time.isBefore(closeTime);
    }
}
