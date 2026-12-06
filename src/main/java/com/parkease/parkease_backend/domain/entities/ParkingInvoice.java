package com.parkease.parkease_backend.domain.entities;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ParkingInvoice {

    @Id
    private String invoiceId = UUID.randomUUID().toString();

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", unique = true)
    private Reservation reservation;

    @Column(nullable = false)
    private String customerId;

    private long billedDurationMinutes;      // setelah dikurangi grace period

    @Column(precision = 12, scale = 2) private BigDecimal baseAmount;
    @Column(precision = 12, scale = 2) private BigDecimal overnightSurchargeApplied;
    @Column(precision = 12, scale = 2) private BigDecimal discountAmount;
    @Column(precision = 12, scale = 2) private BigDecimal totalAmount;

    private LocalDateTime generatedAt;

    @Builder
    public ParkingInvoice(Reservation reservation, long billedDurationMinutes,
                          BigDecimal baseAmount, BigDecimal overnightSurchargeApplied,
                          BigDecimal discountAmount, BigDecimal totalAmount) {
        this.reservation = reservation;
        this.customerId = reservation.getCustomerId();
        this.billedDurationMinutes = billedDurationMinutes;
        this.baseAmount = baseAmount;
        this.overnightSurchargeApplied = overnightSurchargeApplied;
        this.discountAmount = discountAmount;
        this.totalAmount = totalAmount;
        this.generatedAt = LocalDateTime.now();
    }
}