package com.example.guesthouse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import com.example.guesthouse.Dtos.*;
import java.net.URI;
import java.net.http.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ReceiptNumberTest {
    static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");
    @MockitoBean Clock clock;
    @Autowired BookingService service;
    @Value("${local.server.port}") int port;

    void today(int year, int month, int day) {
        when(clock.getZone()).thenReturn(ZONE);
        when(clock.instant()).thenReturn(
                LocalDateTime.of(year, month, day, 12, 0).atZone(ZONE).toInstant());
    }

    @BeforeEach
    void setDate() {
        today(2027, 3, 31);
    }

    Long night(String house, String type) {
        return service.create(new CreateRoomNight(house, type,
                LocalDate.of(2027, 5, 1), LocalTime.NOON, 20)).id();
    }

    String book(Long nightId) {
        return service.book(UUID.randomUUID().toString(),
                new CreateBooking(nightId, "Ravi", "9876543210", 1)).receiptNumber();
    }

    @Test
    void sequenceRestartsInApril() {
        Long id = night("AAA", "Standard");
        assertEquals("AAA/2026-27/000001", book(id));
        today(2027, 4, 1);
        assertEquals("AAA/2027-28/000001", book(id));
    }

    @Test
    void guestHousesAreIndependent() {
        Long first = night("BBB", "Standard");
        Long second = night("CCC", "Standard");
        assertEquals("BBB/2026-27/000001", book(first));
        assertEquals("BBB/2026-27/000002", book(first));
        assertEquals("CCC/2026-27/000001", book(second));
    }

    @Test
    void simultaneousBookingsGetUniqueNumbersWithoutGaps() {
        List<Long> ids = List.of(night("DDD", "Standard"), night("DDD", "Deluxe"));
        HttpClient client = HttpClient.newHttpClient();
        var calls = java.util.stream.IntStream.range(0, 20).mapToObj(i -> {
            String json = """
                    {"roomNightId": %d, "devoteeName": "Ravi", "phone": "9876543210", "rooms": 1}
                    """.formatted(ids.get(i % 2));
            var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/bookings"))
                    .header("Content-Type", "application/json")
                    .header("Idempotency-Key", UUID.randomUUID().toString())
                    .POST(HttpRequest.BodyPublishers.ofString(json)).build();
            return client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
        }).toList();
        calls.forEach(c -> assertEquals(201, c.join().statusCode()));

        // The next number being 21 shows that 1 to 20 were used once each.
        var numbers = calls.stream()
                .map(c -> c.join().body().replaceAll("(?s).*\"receiptNumber\":\"([^\"]+)\".*", "$1"))
                .collect(java.util.stream.Collectors.toSet());
        assertEquals(20, numbers.size());
        assertEquals("DDD/2026-27/000021", book(ids.get(0)));
    }
}
