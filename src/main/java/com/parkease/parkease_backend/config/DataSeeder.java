package com.parkease.parkease_backend.config;

import com.parkease.parkease_backend.domain.OperatingHours;
import com.parkease.parkease_backend.domain.entities.ParkingLot;
import com.parkease.parkease_backend.domain.entities.RateCard;
import com.parkease.parkease_backend.domain.enums.VehicleType;
import com.parkease.parkease_backend.repository.ParkingLotRepository;
import com.parkease.parkease_backend.repository.RateCardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final ParkingLotRepository parkingLotRepository;
    private final RateCardRepository rateCardRepository;

    @Override
    public void run(String... args) {
        // biar ga ke-seed dua kali
        if (rateCardRepository.count() > 0) {
            return;
        }
        seedRateCards();
        seedParkingLots();
    }

    private void seedRateCards() {
        rateCardRepository.saveAll(List.of(
                new RateCard(VehicleType.MOTORCYCLE, new BigDecimal("3000"), new BigDecimal("25000"), new BigDecimal("10000")),
                new RateCard(VehicleType.CAR, new BigDecimal("5000"), new BigDecimal("50000"), new BigDecimal("20000")),
                new RateCard(VehicleType.TRUCK, new BigDecimal("15000"), new BigDecimal("120000"), new BigDecimal("30000"))
        ));
    }

    private void seedParkingLots() {
        ParkingLot jkt = newLot("LOT-JKT01", "ParkEase Jakarta 01", "Jakarta Selatan");
        jkt.addSlot("A-01", VehicleType.CAR, 0);
        jkt.addSlot("A-02", VehicleType.CAR, 0);
        jkt.addSlot("B-01", VehicleType.CAR, 1);
        jkt.addSlot("M-01", VehicleType.MOTORCYCLE, 0);
        jkt.addSlot("M-02", VehicleType.MOTORCYCLE, 0);
        jkt.addSlot("T-01", VehicleType.TRUCK, 0);
        parkingLotRepository.save(jkt);

        parkingLotRepository.save(mallLot("LOT-MTA000", "Mall Taman Anggrek", "Jakarta Barat", "MTA"));
        parkingLotRepository.save(mallLot("LOT-GI000", "Mall Grand Indonesia", "Jakarta Pusat", "GI"));
        parkingLotRepository.save(mallLot("LOT-PIM000", "Pondok Indah Mall", "Jakarta Selatan", "PIM"));
    }

    private ParkingLot mallLot(String lotId, String name, String location, String prefix) {
        ParkingLot lot = newLot(lotId, name, location);
        for (int floor = 0; floor <= 4; floor++) {
            lot.addSlot(slotId(prefix, floor, 0), VehicleType.CAR, floor);
            lot.addSlot(slotId(prefix, floor, 1), VehicleType.TRUCK, floor);
            lot.addSlot(slotId(prefix, floor, 2), VehicleType.MOTORCYCLE, floor);
        }
        return lot;
    }

    private ParkingLot newLot(String lotId, String name, String location) {
        ParkingLot lot = new ParkingLot(lotId, name, location);
        for (DayOfWeek day : DayOfWeek.values()) {
            lot.setOperatingHours(day, new OperatingHours(LocalTime.of(8, 0), LocalTime.of(22, 0)));
        }
        return lot;
    }

    // misal MTA-1002 = lantai 1 nomor 002
    private static String slotId(String prefix, int floor, int counter) {
        return String.format("%s-%d%03d", prefix, floor, counter);
    }
}
