package com.parkease.parkease_backend.repository;

import com.parkease.parkease_backend.domain.entities.ParkingSlot;
import com.parkease.parkease_backend.domain.entities.Reservation;
import com.parkease.parkease_backend.domain.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, String> {

    // cari jadwal yg tabrakan sama jam yg diminta
    @Query("select r from Reservation r where r.slot = :slot and r.status in :statuses "
            + "and r.plannedStartTime < :end and r.plannedEndTime > :start")
    List<Reservation> findOverlapping(@Param("slot") ParkingSlot slot,
                                      @Param("statuses") List<ReservationStatus> statuses,
                                      @Param("start") LocalDateTime start,
                                      @Param("end") LocalDateTime end);

    boolean existsBySlotAndStatus(ParkingSlot slot, ReservationStatus status);
}
