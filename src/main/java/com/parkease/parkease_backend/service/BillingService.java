package com.parkease.parkease_backend.service;

import com.parkease.parkease_backend.domain.entities.ParkingInvoice;
import com.parkease.parkease_backend.domain.entities.RateCard;
import com.parkease.parkease_backend.domain.entities.Reservation;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface BillingService {

    ParkingInvoice generateInvoice(Reservation reservation, RateCard rateCard);

    BigDecimal calculateAmount(LocalDateTime actualStart, LocalDateTime actualEnd, RateCard rateCard);
}
