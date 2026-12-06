package com.parkease.parkease_backend.service.impl;

import com.parkease.parkease_backend.domain.entities.ParkingInvoice;
import com.parkease.parkease_backend.domain.entities.RateCard;
import com.parkease.parkease_backend.domain.entities.Reservation;
import com.parkease.parkease_backend.exception.BusinessRuleException;
import com.parkease.parkease_backend.service.BillingService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.TreeMap;

@Service
public class BillingServiceImpl implements BillingService {

    private static final int BLOCK_MINUTES = 30;
    private static final BigDecimal HALF = new BigDecimal("0.5");

    @Override
    public ParkingInvoice generateInvoice(Reservation reservation, RateCard rateCard) {
        LocalDateTime start = reservation.getActualStartTime();
        LocalDateTime end = reservation.getActualEndTime();
        if (start == null || end == null) {
            throw new BusinessRuleException("Reservation must have actual start and end time before billing");
        }
        checkTimes(start, end);

        BigDecimal base = calculateBase(start, end, rateCard);
        BigDecimal surcharge = calculateSurcharge(start, end, rateCard);
        BigDecimal discount = BigDecimal.ZERO; // belum ada aturan diskon
        BigDecimal total = base.add(surcharge).subtract(discount);

        return new ParkingInvoice(
                reservation.getReservationId(),
                reservation.getCustomerId(),
                billedMinutes(start, end, rateCard),
                money(base),
                money(surcharge),
                money(discount),
                money(total));
    }

    @Override
    public BigDecimal calculateAmount(LocalDateTime actualStart, LocalDateTime actualEnd, RateCard rateCard) {
        checkTimes(actualStart, actualEnd);
        BigDecimal base = calculateBase(actualStart, actualEnd, rateCard);
        BigDecimal surcharge = calculateSurcharge(actualStart, actualEnd, rateCard);
        return money(base.add(surcharge));
    }

    private long billedMinutes(LocalDateTime start, LocalDateTime end, RateCard rateCard) {
        long totalMinutes = Duration.between(start, end).toMinutes();
        long billed = totalMinutes - rateCard.getGracePeriodMinutes();
        return Math.max(billed, 0);
    }

    // blok 30 menit mulai dihitung abis grace period.
    // tiap blok masuk ke tanggal pas blok itu mulai, terus daily cap dipasang per tanggal
    private BigDecimal calculateBase(LocalDateTime start, LocalDateTime end, RateCard rateCard) {
        Map<LocalDate, Integer> blocksPerDay = new TreeMap<>();

        LocalDateTime blockStart = start.plusMinutes(rateCard.getGracePeriodMinutes());
        while (blockStart.isBefore(end)) {
            LocalDate day = blockStart.toLocalDate();
            blocksPerDay.put(day, blocksPerDay.getOrDefault(day, 0) + 1);
            blockStart = blockStart.plusMinutes(BLOCK_MINUTES);
        }

        BigDecimal blockPrice = rateCard.getHourlyRate().multiply(HALF);
        BigDecimal total = BigDecimal.ZERO;
        for (int blocks : blocksPerDay.values()) {
            BigDecimal dayAmount = blockPrice.multiply(BigDecimal.valueOf(blocks));
            if (dayAmount.compareTo(rateCard.getDailyCap()) > 0) {
                dayAmount = rateCard.getDailyCap();
            }
            total = total.add(dayAmount);
        }
        return total;
    }

    // surcharge kena sekali tiap lewat jam 00:00
    private BigDecimal calculateSurcharge(LocalDateTime start, LocalDateTime end, RateCard rateCard) {
        // masih dalam grace period, gratis
        if (!start.plusMinutes(rateCard.getGracePeriodMinutes()).isBefore(end)) {
            return BigDecimal.ZERO;
        }

        int crossings = 0;
        LocalDateTime midnight = start.toLocalDate().plusDays(1).atStartOfDay();
        while (midnight.isBefore(end)) {
            crossings++;
            midnight = midnight.plusDays(1);
        }
        return rateCard.getOvernightSurcharge().multiply(BigDecimal.valueOf(crossings));
    }

    private void checkTimes(LocalDateTime start, LocalDateTime end) {
        if (end.isBefore(start)) {
            throw new BusinessRuleException("End time must not be before start time");
        }
    }

    private BigDecimal money(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
