package com.parkease.parkease_backend.domain.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AccessLevel;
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
    private String invoiceId = "INV-" + UUID.randomUUID();

    @Column(nullable = false, unique = true)
    private String reservationId;

    @Column(nullable = false)
    private String customerId;

    private long billedDurationMinutes; // udah dipotong grace period

    @Column(precision = 12, scale = 2) private BigDecimal baseAmount;
    @Column(precision = 12, scale = 2) private BigDecimal overnightSurchargeApplied;
    @Column(precision = 12, scale = 2) private BigDecimal discountAmount;
    @Column(precision = 12, scale = 2) private BigDecimal totalAmount;

    private LocalDateTime generatedAt;

    public ParkingInvoice(String reservationId, String customerId, long billedDurationMinutes,
                          BigDecimal baseAmount, BigDecimal overnightSurchargeApplied,
                          BigDecimal discountAmount, BigDecimal totalAmount) {
        this.reservationId = reservationId;
        this.customerId = customerId;
        this.billedDurationMinutes = billedDurationMinutes;
        this.baseAmount = baseAmount;
        this.overnightSurchargeApplied = overnightSurchargeApplied;
        this.discountAmount = discountAmount;
        this.totalAmount = totalAmount;
        this.generatedAt = LocalDateTime.now();
    }
}
