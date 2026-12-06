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
    public void run(String... args) throws Exception {
        seedRateCards();
        seedParkingLots();
    }

    private void seedRateCards() {

        rateCardRepository.saveAll(List.of(
                new RateCard(VehicleType.MOTORCYCLE, BigDecimal.valueOf(2000), BigDecimal.valueOf(15000), BigDecimal.valueOf(20000)),
                new RateCard(VehicleType.CAR, BigDecimal.valueOf(5000), BigDecimal.valueOf(40000), BigDecimal.valueOf(50000)),
                new RateCard(VehicleType.TRUCK, BigDecimal.valueOf(8000), BigDecimal.valueOf(70000), BigDecimal.valueOf(80000))
        ));
    }

    private void seedParkingLots() {
        populateMtaParkingLot();
        populateGIParkingLot();
        populatePIMParkingLot();
    }

    private void populateMtaParkingLot() {
        ParkingLot parkingLot = new ParkingLot("LOT-MTA000", "Mall Taman Anggrek", "Jakarta Barat");

        for (DayOfWeek day : DayOfWeek.values()) {
            parkingLot.setOperatingHours(day, new OperatingHours(LocalTime.of(8, 0), LocalTime.of(22, 0)));
        }

        for (int i = 0; i <= 4; i++) {
            parkingLot.addSlot(constructSlotId("MTA", i, 0), VehicleType.CAR, i);
            parkingLot.addSlot(constructSlotId("MTA", i, 1), VehicleType.TRUCK, i);
            parkingLot.addSlot(constructSlotId("MTA", i, 2), VehicleType.MOTORCYCLE, i);
        }
        parkingLotRepository.save(parkingLot);
    }

    private void populateGIParkingLot() {
        ParkingLot parkingLot = new ParkingLot("LOT-GI000", "Mall Grand Indonesia", "Jakarta Pusat");

        for (DayOfWeek day : DayOfWeek.values()) {
            parkingLot.setOperatingHours(day, new OperatingHours(LocalTime.of(8, 0), LocalTime.of(22, 0)));
        }

        for (int i = 0; i <= 4; i++) {
            parkingLot.addSlot(constructSlotId("GI", i, 0), VehicleType.CAR, i);
            parkingLot.addSlot(constructSlotId("GI", i, 1), VehicleType.TRUCK, i);
            parkingLot.addSlot(constructSlotId("GI", i, 2), VehicleType.MOTORCYCLE, i);
        }
        parkingLotRepository.save(parkingLot);
    }

    private void populatePIMParkingLot() {
        ParkingLot parkingLot = new ParkingLot("LOT-PIM000", "Pondok Indah Mall", "Jakarta Pusat");

        for (DayOfWeek day : DayOfWeek.values()) {
            parkingLot.setOperatingHours(day, new OperatingHours(LocalTime.of(8, 0), LocalTime.of(22, 0)));
        }

        for (int i = 0; i <= 4; i++) {
            parkingLot.addSlot(constructSlotId("PIM", i, 0), VehicleType.CAR, i);
            parkingLot.addSlot(constructSlotId("PIM", i, 1), VehicleType.TRUCK, i);
            parkingLot.addSlot(constructSlotId("PIM", i, 2), VehicleType.MOTORCYCLE, i);
        }
        parkingLotRepository.save(parkingLot);
    }

    private static String constructSlotId(String prefix, int floor, int counter){
        return String.format("%s-%d%03d", prefix, floor, counter);
    }

}
