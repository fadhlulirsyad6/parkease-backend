package com.parkease.parkease_backend.api;

import com.jayway.jsonpath.JsonPath;
import com.parkease.parkease_backend.domain.entities.ParkingLot;
import com.parkease.parkease_backend.domain.enums.VehicleType;
import com.parkease.parkease_backend.repository.ParkingLotRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ReservationApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ParkingLotRepository lotRepository;

    private static int lotCounter = 0;

    private String createLot() {
        String lotId = "LOT-API" + (++lotCounter);
        ParkingLot lot = new ParkingLot(lotId, "Api Lot", "Jakarta");
        lot.addSlot("B-01", VehicleType.CAR, 1);
        lot.addSlot("A-01", VehicleType.CAR, 0);
        lotRepository.save(lot);
        return lotId;
    }

    private String reservationJson(String lotId, String start, String end) {
        return """
                {
                  "lotId": "%s",
                  "vehicleType": "CAR",
                  "licensePlate": "B 1234 XYZ",
                  "customerId": "CUST-001",
                  "plannedStartTime": "%s",
                  "plannedEndTime": "%s"
                }
                """.formatted(lotId, start, end);
    }

    private String createReservation(String lotId, String start, String end) throws Exception {
        String body = mockMvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reservationJson(lotId, start, end)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.reservationId");
    }

    @Test
    void createReservation_returns201WithSlotAndIsoDates() throws Exception {
        String lotId = createLot();

        mockMvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reservationJson(lotId, "2024-03-15T09:00:00", "2024-03-15T13:00:00")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reservationId").exists())
                .andExpect(jsonPath("$.slotId").value("A-01"))
                .andExpect(jsonPath("$.floorLevel").value(0))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.plannedStartTime").value("2024-03-15T09:00:00"))
                .andExpect(jsonPath("$.plannedEndTime").value("2024-03-15T13:00:00"));
    }

    @Test
    void createReservation_invalidBody_returns400WithFieldList() throws Exception {
        String body = """
                { "lotId": "WRONG", "vehicleType": "CAR", "licensePlate": "" }
                """;

        mockMvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.invalidFields[*].field", hasItem("lotId")))
                .andExpect(jsonPath("$.invalidFields[*].field", hasItem("licensePlate")))
                .andExpect(jsonPath("$.invalidFields[*].field", hasItem("customerId")))
                .andExpect(jsonPath("$.invalidFields[*].field", hasItem("plannedStartTime")));
    }

    @Test
    void createReservation_unknownVehicleType_returns400() throws Exception {
        String body = reservationJson(createLot(), "2024-03-15T09:00:00", "2024-03-15T10:00:00")
                .replace("\"CAR\"", "\"BIKE\"");

        mockMvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.invalidFields[0].field").value("vehicleType"));
    }

    @Test
    void createReservation_noSlotLeft_returns409() throws Exception {
        String lotId = createLot();
        createReservation(lotId, "2024-03-15T09:00:00", "2024-03-15T13:00:00");
        createReservation(lotId, "2024-03-15T09:00:00", "2024-03-15T13:00:00");

        mockMvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reservationJson(lotId, "2024-03-15T10:00:00", "2024-03-15T11:00:00")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void createReservation_unknownLot_returns404() throws Exception {
        mockMvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reservationJson("LOT-NOPE1", "2024-03-15T09:00:00", "2024-03-15T10:00:00")))
                .andExpect(status().isNotFound());
    }

    @Test
    void availability_returnsFreeSlotsOrderedByFloor() throws Exception {
        String lotId = createLot();

        mockMvc.perform(get("/api/v1/lots/" + lotId + "/availability")
                        .param("vehicleType", "CAR")
                        .param("startTime", "2024-03-15T09:00:00")
                        .param("endTime", "2024-03-15T10:00:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].slotId").value("A-01"))
                .andExpect(jsonPath("$[0].floorLevel").value(0))
                .andExpect(jsonPath("$[1].slotId").value("B-01"));
    }

    @Test
    void fullLifecycle_checkInAndCheckOut_returnsInvoiceWithStringAmounts() throws Exception {
        String lotId = createLot();
        String id = createReservation(lotId, "2024-03-15T09:00:00", "2024-03-15T13:00:00");

        mockMvc.perform(post("/api/v1/reservations/" + id + "/check-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"actualStartTime\": \"2024-03-15T09:00:00\" }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        mockMvc.perform(post("/api/v1/reservations/" + id + "/check-out")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"actualEndTime\": \"2024-03-15T12:45:00\" }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservation.status").value("COMPLETED"))
                .andExpect(jsonPath("$.invoice.billedDurationMinutes").value(210))
                .andExpect(jsonPath("$.invoice.totalAmount").value("17500.00"));

        mockMvc.perform(get("/api/v1/invoices/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.baseAmount").value("17500.00"))
                .andExpect(jsonPath("$.overnightSurchargeApplied").value("0.00"));
    }

    @Test
    void checkOut_pendingReservation_returns422() throws Exception {
        String id = createReservation(createLot(), "2024-03-15T09:00:00", "2024-03-15T13:00:00");

        mockMvc.perform(post("/api/v1/reservations/" + id + "/check-out")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"actualEndTime\": \"2024-03-15T12:45:00\" }"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void cancel_returnsCancelledReservationWithLateFlag() throws Exception {
        String id = createReservation(createLot(), "2024-03-15T09:00:00", "2024-03-15T13:00:00");

        // 2024 udah lewat, pasti late
        mockMvc.perform(delete("/api/v1/reservations/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"reason\": \"change of plans\" }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.lateCancellation").value(true));
    }

    @Test
    void extend_activeReservation_returnsNewEndTime() throws Exception {
        String id = createReservation(createLot(), "2024-03-15T09:00:00", "2024-03-15T13:00:00");
        mockMvc.perform(post("/api/v1/reservations/" + id + "/check-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"actualStartTime\": \"2024-03-15T09:00:00\" }"))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/v1/reservations/" + id + "/extend")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"newEndTime\": \"2024-03-15T15:00:00\" }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plannedEndTime").value("2024-03-15T15:00:00"));
    }

    @Test
    void unknownUrl_returns404NotServerError() throws Exception {
        mockMvc.perform(get("/favicon.ico"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getInvoice_unknownReservation_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/invoices/RES-does-not-exist"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
