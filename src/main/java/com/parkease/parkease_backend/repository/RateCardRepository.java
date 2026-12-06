package com.parkease.parkease_backend.repository;

import com.parkease.parkease_backend.domain.entities.RateCard;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RateCardRepository extends JpaRepository<RateCard, Long> {
}
