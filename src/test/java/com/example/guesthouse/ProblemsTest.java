package com.example.guesthouse;

import static org.junit.jupiter.api.Assertions.*;

import com.example.guesthouse.Dtos.*;
import java.net.URI;
import java.net.http.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProblemsTest {
    @Autowired BookingService service;
    @Autowired BookingRepository bookings;
    @Value("${local.server.port}") int port;
    final HttpClient client = HttpClient.newHttpClient();

    RoomNightView night(int daysAhead, LocalTime checkIn, int rooms) {
        LocalDate date = LocalDate.now(ZoneId.of("Asia/Kolkata")).plusDays(daysAhead);
        return service.create(new CreateRoomNight("House " + UUID.randomUUID(), "Standard",
                date, checkIn, rooms));
    }

    HttpRequest booking(Long nightId) {
        String json = """
                {"roomNightId": %d, "devoteeName": "Ravi", "phone": "9876543210", "rooms": 1}
                """.formatted(nightId);
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/bookings"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json)).build();
    }

    @Test
    void fiftyRequestsForTenRooms() {
        var night = night(1, LocalTime.NOON, 10);
        long before = bookings.count();
        var calls = java.util.stream.IntStream.range(0, 50)
                .mapToObj(i -> client.sendAsync(booking(night.id()),
                        HttpResponse.BodyHandlers.ofString()))
                .toList();
        var codes = calls.stream().map(c -> c.join().statusCode()).toList();

        assertEquals(10, Collections.frequency(codes, 201));
        assertEquals(40, Collections.frequency(codes, 409));
        assertEquals(10, bookings.count() - before);
        assertEquals(0, service.getRoomNight(night.id()).remainingRooms());
    }
}
