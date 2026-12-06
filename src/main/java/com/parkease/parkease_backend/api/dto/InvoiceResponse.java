package com.parkease.parkease_backend.api.dto;

import com.parkease.parkease_backend.domain.entities.ParkingInvoice;

import java.time.LocalDateTime;

// nominal uang dikirim string biar ga jadi float di JSON
public record InvoiceResponse(
        String invoiceId,
        String reservationId,
        String customerId,
        long billedDurationMinutes,
        String baseAmount,
        String overnightSurchargeApplied,
        String discountAmount,
        String totalAmount,
        LocalDateTime generatedAt
) {

    public static InvoiceResponse from(ParkingInvoice invoice) {
        return new InvoiceResponse(
                invoice.getInvoiceId(),
                invoice.getReservationId(),
                invoice.getCustomerId(),
                invoice.getBilledDurationMinutes(),
                invoice.getBaseAmount().toPlainString(),
                invoice.getOvernightSurchargeApplied().toPlainString(),
                invoice.getDiscountAmount().toPlainString(),
                invoice.getTotalAmount().toPlainString(),
                invoice.getGeneratedAt()
        );
    }
}
