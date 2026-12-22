# Room Booking API

## Setup
Requires JDK 17+ and Maven.
Run with `mvn spring-boot:run`.

## Decisions and why
- One `RoomNight` row per guest house, room type and night, because availability is defined at that level.
- Rooms are reserved with a single conditional update, chosen over read-then-write, which can overbook.
- H2 file database with AUTO_SERVER, so two copies on one machine share it. Copies on separate machines need a database server such as PostgreSQL.
- No double booking: the database checks and decrements in one statement, so it holds across app copies (no Java locks).
- Safe retries: each booking needs an Idempotency-Key header. The client creates one per booking and reuses it on resend. A unique constraint stops duplicates. The same key with different data gets 422.
- A resend returns the same booking with its current status. Rejected requests are not stored, so a resend of one is tried again.
- Cancelling twice returns the cancelled booking (200) and releases nothing more.
- Cancellation closes at check-in time, in Asia/Kolkata.
- There is no login, so anyone with a booking id can cancel it.
- One booking covers one night.

- Receipt numbers come from a counter row per guest house and financial year, updated in the booking transaction: no duplicates, and failed bookings leave no gap. A database sequence was not used because it leaves gaps.
- The financial year follows the booking date in India time, not the night booked.
- guestHouse is the short code, such as SNG. A cancelled booking keeps its receipt number.

## Pull requests
- P1: (link)
- P2: (link)
- P3: (link)
- P4: (link)
- P5: (link)

## How to test
Automated: `mvn test`.

Sample requests (use today's date or later):

    curl -i localhost:8080/api/room-nights -H 'Content-Type: application/json' \
      -d '{"guestHouse":"SNG","roomType":"Standard","night":"2027-01-10","checkInTime":"14:00","rooms":8}'

    curl -i localhost:8080/api/bookings -H 'Content-Type: application/json' -H 'Idempotency-Key: counter1-0001' \
      -d '{"roomNightId":1,"devoteeName":"Ravi","phone":"9876543210","rooms":2}'

    curl -i localhost:8080/api/room-nights/1
    curl -i localhost:8080/api/bookings/1
    curl -i -X POST localhost:8080/api/bookings/1/cancel

Second copy: `mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081`

Errors all look like `{"status":409,"message":"...","details":[]}`.
