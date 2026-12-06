package com.parkease.parkease_backend.service;

import com.parkease.parkease_backend.domain.entities.ParkingInvoice;
import com.parkease.parkease_backend.domain.entities.RateCard;
import com.parkease.parkease_backend.domain.enums.VehicleType;
import com.parkease.parkease_backend.service.impl.BillingServiceImpl;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BillingServiceTest {

    private final BillingService billingService = new BillingServiceImpl();

    private final RateCard car = new RateCard(VehicleType.CAR,
            new BigDecimal("5000"), new BigDecimal("50000"), new BigDecimal("20000"));
    private final RateCard truck = new RateCard(VehicleType.TRUCK,
            new BigDecimal("15000"), new BigDecimal("120000"), new BigDecimal("30000"));
    private final RateCard motorcycle = new RateCard(VehicleType.MOTORCYCLE,
            new BigDecimal("3000"), new BigDecimal("25000"), new BigDecimal("10000"));

    private static LocalDateTime time(int day, int hour, int minute) {
        return LocalDateTime.of(2024, 3, day, hour, minute);
    }

    @Test
    void caseA_standardHourlyBilling_isSevenBlocks() {
        BigDecimal total = billingService.calculateAmount(time(15, 9, 0), time(15, 12, 45), car);

        assertEquals(new BigDecimal("17500.00"), total);
    }

    @Test
    void caseB_multiDayStay_appliesDailyCapAndOneOvernightSurcharge() {
        BigDecimal total = billingService.calculateAmount(time(15, 7, 0), time(16, 9, 0), truck);

        // 120rb (cap) + 30rb surcharge + 120rb (cap)
        assertEquals(new BigDecimal("270000.00"), total);
    }

    @Test
    void caseC_stayWithinGracePeriod_isFree() {
        BigDecimal total = billingService.calculateAmount(time(15, 14, 0), time(15, 14, 12), motorcycle);

        assertEquals(new BigDecimal("0.00"), total);
    }

    @Test
    void exactlyOnThirtyMinuteBoundary_doesNotRoundUp() {
        // 75 - 15 grace = 60 menit, pas 2 blok
        BigDecimal total = billingService.calculateAmount(time(15, 9, 0), time(15, 10, 15), car);

        assertEquals(new BigDecimal("5000.00"), total);
    }

    @Test
    void oneMinutePastBoundary_roundsUpToNextBlock() {
        // 61 menit, jadi 3 blok
        BigDecimal total = billingService.calculateAmount(time(15, 9, 0), time(15, 10, 16), car);

        assertEquals(new BigDecimal("7500.00"), total);
    }

    @Test
    void twoMidnightCrossings_surchargeAppliedTwice() {
        // tgl 15: 8 blok = 20rb, tgl 16: 48 blok kena cap 50rb, tgl 17: 16 blok = 40rb
        // + surcharge 2 x 20rb
        BigDecimal total = billingService.calculateAmount(time(15, 20, 0), time(17, 8, 0), car);

        assertEquals(new BigDecimal("150000.00"), total);
    }

    @Test
    void generateInvoice_caseB_fillsAllFields() {
        var reservation = TestData.completedReservation("CUST-001", time(15, 7, 0), time(16, 9, 0), VehicleType.TRUCK);

        ParkingInvoice invoice = billingService.generateInvoice(reservation, truck);

        assertEquals(reservation.getReservationId(), invoice.getReservationId());
        assertEquals("CUST-001", invoice.getCustomerId());
        assertEquals(1545, invoice.getBilledDurationMinutes());
        assertEquals(new BigDecimal("240000.00"), invoice.getBaseAmount());
        assertEquals(new BigDecimal("30000.00"), invoice.getOvernightSurchargeApplied());
        assertEquals(new BigDecimal("0.00"), invoice.getDiscountAmount());
        assertEquals(new BigDecimal("270000.00"), invoice.getTotalAmount());
    }
}
