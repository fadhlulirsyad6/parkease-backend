package com.parkease.parkease_backend.api;

import com.parkease.parkease_backend.api.dto.InvoiceResponse;
import com.parkease.parkease_backend.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final ReservationService reservationService;

    @GetMapping("/{reservationId}")
    public InvoiceResponse getInvoice(@PathVariable String reservationId) {
        return InvoiceResponse.from(reservationService.getInvoice(reservationId));
    }
}
