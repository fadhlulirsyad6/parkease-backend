package com.parkease.parkease_backend.repository;

import com.parkease.parkease_backend.domain.entities.RateCard;
import com.parkease.parkease_backend.domain.enums.VehicleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RateCardRepository extends JpaRepository<RateCard, Long> {

    Optional<RateCard> findByVehicleType(VehicleType vehicleType);
}
