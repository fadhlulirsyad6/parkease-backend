# ParkEase Backend

Parking reservation and billing API. Java 21, Spring Boot 3.4, Maven, H2 in-memory database.

## Requirements

- JDK 21 (`java -version` must show 21 or higher, and `JAVA_HOME` must point to it).
- Internet access on the first run. The Maven Wrapper (`mvnw`) downloads Maven and the dependencies,
  so Maven does not need to be installed.

## Build and run

Run from the project folder:

```
./mvnw spring-boot:run          # Linux / macOS / Git Bash
mvnw.cmd spring-boot:run        # Windows CMD
.\mvnw.cmd spring-boot:run      # Windows PowerShell
```

This compiles the code and starts the app on http://localhost:8080. Stop it with `Ctrl+C`.

Sample data (rate cards and lots `LOT-JKT01`, `LOT-MTA000`, `LOT-GI000`, `LOT-PIM000`) is loaded at startup
by `DataSeeder`. Quick check:

```
curl "http://localhost:8080/api/v1/lots/LOT-JKT01/availability?vehicleType=CAR&startTime=2024-03-15T09:00:00&endTime=2024-03-15T10:00:00"
```

H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:testdb`, user `sa`, empty password).

## Run tests

```
./mvnw test                     # Linux / macOS / Git Bash
mvnw.cmd test                   # Windows CMD
.\mvnw.cmd test                 # Windows PowerShell
```

The console shows the result per test class and a summary at the end, for example
`Tests run: 28, Failures: 0, Errors: 0` and `BUILD SUCCESS`.
Detailed reports per test class are saved in `target/surefire-reports/` (`.txt` and `.xml` files).

- `service/BillingServiceTest` – plain unit tests for billing (Case A, B, C, boundaries, midnight crossings).
- `service/ReservationServiceTest` – reservation rules, run against H2 (includes a concurrent booking test).
- `api/ReservationApiTest` – HTTP tests with MockMvc (status codes, JSON format).

## Example

```
curl -X POST localhost:8080/api/v1/reservations -H "Content-Type: application/json" -d '{
  "lotId": "LOT-JKT01", "vehicleType": "CAR", "licensePlate": "B 1234 XYZ",
  "customerId": "CUST-001", "plannedStartTime": "2024-03-15T09:00:00", "plannedEndTime": "2024-03-15T13:00:00"}'
```

A Postman collection with all endpoints (happy flow and error cases, with test scripts) is in
`postman/ParkEase.postman_collection.json`. Import it in Postman and run it with the Collection Runner.

## Assumptions

- **Late cancellation flag** is stored on `Reservation` (`lateCancellation`, plus `cancelReason`). It is `true`
  when the cancel happens less than 30 minutes before `plannedStartTime`, or after it. Cancel uses the server clock.
- **Check-in window** is plannedStartTime ± 30 minutes. Exactly 30 minutes late is still allowed.
  Earlier than 30 minutes before start → 422. Later than 30 minutes after start → reservation becomes `NO_SHOW`
  (returned with HTTP 200) and the slot is released.
- **Overlap** uses half-open windows: a booking ending at 11:00 does not conflict with one starting at 11:00.
  Only `PENDING` and `ACTIVE` reservations block a slot.
- **Slot status** shows the current use of the slot: `OCCUPIED` if it has an `ACTIVE` reservation, otherwise
  `RESERVED` if it has a `PENDING` one, otherwise `AVAILABLE`. `MAINTENANCE` slots are never booked or changed.
  Availability itself is decided by the time windows, not by this status.
- **Extend** is only allowed for `ACTIVE` reservations, and the new end time must be later than the current one.
- **Billing**
  - Grace period is taken from the start of the stay. 30-minute blocks start after the grace period.
  - Each block belongs to the calendar day in which it starts. The daily cap is applied per day to block charges only;
    the overnight surcharge is added on top and is not capped.
  - Overnight surcharge is charged once for every 00:00 strictly inside the stay. Checking out at exactly 00:00
    is not a crossing.
  - If the stay is within the grace period, everything (including surcharge) is Rp 0.
  - `discountAmount` is always 0, because no discount rules are given.
  - Rounding to 2 decimals with `HALF_UP` is done only on the final amounts.
- Operating hours are stored per lot but are not checked when booking (no rule given).
- Reservation times in the past are accepted, so the examples from the assignment (2024) work.
- Monetary values in JSON are strings (e.g. `"17500.00"`), dates are ISO-8601 strings.

## Error codes

| Code | When |
|---|---|
| 400 | invalid/missing fields, bad JSON, bad query params (body lists the fields) |
| 404 | lot, reservation or invoice not found |
| 409 | no free slot / double-booking / extend conflict / concurrent update of the same reservation |
| 422 | business rule broken (wrong status, end before start, check-in too early) |
| 500 | unexpected error |

## Design notes and limitations

- **Concurrency**: `createReservation` locks all slot rows of that vehicle type in the lot
  (`SELECT ... FOR UPDATE`) inside the transaction, then checks overlaps and saves. A second request waits for
  the first one to commit, so it sees the new booking. `extendReservation` locks the single slot. `Reservation`
  also has a `@Version` field so two updates on the same reservation cannot both win.
  Locking all slots of a type is simple but means bookings for the same lot and type are handled one at a time.
- Data is in memory and lost on restart. Switching to a real database only needs a different datasource config.
- The overlap check uses planned times. A vehicle that stays longer than `plannedEndTime` is not considered,
  so the next booking could start while the car is still there.
- `ReservationRequest` is used by both the API and the service, as in the given interface.
- No authentication.
