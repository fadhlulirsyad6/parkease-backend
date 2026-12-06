package com.parkease.parkease_backend.repository;

import com.parkease.parkease_backend.domain.entities.ParkingInvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ParkingInvoiceRepository extends JpaRepository<ParkingInvoice, String> {

    Optional<ParkingInvoice> findByReservationId(String reservationId);
}
