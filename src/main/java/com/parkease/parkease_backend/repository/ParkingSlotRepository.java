package com.parkease.parkease_backend.repository;

import com.parkease.parkease_backend.domain.ParkingSlotId;
import com.parkease.parkease_backend.domain.entities.ParkingSlot;
import com.parkease.parkease_backend.domain.enums.VehicleType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, ParkingSlotId> {

    @Query("select s from ParkingSlot s where s.id.lotId = :lotId and s.vehicleType = :type "
            + "order by s.floorLevel, s.id.slotId")
    List<ParkingSlot> findByLotAndType(@Param("lotId") String lotId, @Param("type") VehicleType type);

    // sama kayak atas, tapi row-nya di-lock sampe transaksi selesai
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ParkingSlot s where s.id.lotId = :lotId and s.vehicleType = :type "
            + "order by s.floorLevel, s.id.slotId")
    List<ParkingSlot> findByLotAndTypeForUpdate(@Param("lotId") String lotId, @Param("type") VehicleType type);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ParkingSlot s where s.id = :id")
    Optional<ParkingSlot> findByIdForUpdate(@Param("id") ParkingSlotId id);
}
