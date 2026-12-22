# Room Booking API

## Setup
Requires JDK 17+ and Maven.
Run with `mvn spring-boot:run`.

## Decisions and why
- One `RoomNight` row per guest house, room type and night, because availability is defined at that level.
- Rooms are reserved with a single conditional update, chosen over read-then-write, which can overbook.
- H2 file database with AUTO_SERVER, so two copies on one machine share it. Copies on separate machines need a database server such as PostgreSQL.
- No double booking: the database checks and decrements in one statement, so it holds across app copies (no Java locks).
- One booking covers one night.

## How to test
Automated: `mvn test`.

Sample requests (use today's date or later):

    curl -i localhost:8080/api/room-nights -H 'Content-Type: application/json' \
      -d '{"guestHouse":"Ashram","roomType":"Standard","night":"2027-01-10","checkInTime":"14:00","rooms":8}'

    curl -i localhost:8080/api/bookings -H 'Content-Type: application/json' \
      -d '{"roomNightId":1,"devoteeName":"Ravi","phone":"9876543210","rooms":2}'

    curl -i localhost:8080/api/room-nights/1
    curl -i localhost:8080/api/bookings/1

Second copy: `mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081`

Errors all look like `{"status":409,"message":"...","details":[]}`.
