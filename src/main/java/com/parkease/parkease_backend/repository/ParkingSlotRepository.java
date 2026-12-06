package com.parkease.parkease_backend.repository;

import com.parkease.parkease_backend.domain.ParkingSlotId;
import com.parkease.parkease_backend.domain.entities.ParkingSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, ParkingSlotId> {

    List<ParkingSlot> findByLotId(String lotId);
}
