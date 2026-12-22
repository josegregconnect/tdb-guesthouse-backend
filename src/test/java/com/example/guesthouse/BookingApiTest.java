package com.example.guesthouse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.guesthouse.Dtos.*;
import java.time.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class BookingApiTest {
    @Autowired BookingService service;
    @Autowired WebApplicationContext context;

    @Test
    void bookingReducesRemainingAndRejectsOverbooking() throws Exception {
        var night = service.create(new CreateRoomNight("Ashram", "Standard",
                LocalDate.now().plusDays(1), LocalTime.of(14, 0), 8));
        service.book("key-1", new CreateBooking(night.id(), "Ravi", "9876543210", 2));
        assertEquals(6, service.getRoomNight(night.id()).remainingRooms());

        MockMvcBuilders.webAppContextSetup(context).build()
                .perform(post("/api/bookings").header("Idempotency-Key", "key-2").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"roomNightId": %d, "devoteeName": "Anu", "phone": "9876543211", "rooms": 7}
                            """.formatted(night.id())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Only 6 room(s) remaining"));

        assertEquals(6, service.getRoomNight(night.id()).remainingRooms());
    }
}
