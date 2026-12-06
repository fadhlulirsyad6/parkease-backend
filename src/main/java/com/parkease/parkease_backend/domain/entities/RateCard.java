package com.parkease.parkease_backend.domain.entities;

import com.parkease.parkease_backend.domain.enums.VehicleType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RateCard {

    public static final int DEFAULT_GRACE_MINUTES = 15;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private VehicleType vehicleType;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal hourlyRate;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal dailyCap;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal overnightSurcharge;

    private int gracePeriodMinutes;

    public RateCard(VehicleType vehicleType, BigDecimal hourlyRate, BigDecimal dailyCap, BigDecimal overnightSurcharge) {
        this(vehicleType, hourlyRate, dailyCap, overnightSurcharge, DEFAULT_GRACE_MINUTES);
    }

    public RateCard(VehicleType vehicleType, BigDecimal hourlyRate, BigDecimal dailyCap,
                    BigDecimal overnightSurcharge, int gracePeriodMinutes) {
        this.vehicleType = vehicleType;
        this.hourlyRate = hourlyRate;
        this.dailyCap = dailyCap;
        this.overnightSurcharge = overnightSurcharge;
        this.gracePeriodMinutes = gracePeriodMinutes;
    }
}
