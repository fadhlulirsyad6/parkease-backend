package com.parkease.parkease_backend.api.dto;

public record CheckOutResponse(ReservationResponse reservation, InvoiceResponse invoice) {
}
