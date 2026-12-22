package com.example.guesthouse;

import com.example.guesthouse.Dtos.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class BookingController {
    private final BookingService service;

    BookingController(BookingService service) {
        this.service = service;
    }

    @PostMapping("/room-nights")
    @ResponseStatus(HttpStatus.CREATED)
    RoomNightView create(@Valid @RequestBody CreateRoomNight req) {
        return service.create(req);
    }

    @GetMapping("/room-nights/{id}")
    RoomNightView roomNight(@PathVariable("id") Long id) {
        return service.getRoomNight(id);
    }

    @PostMapping("/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    BookingView book(@Valid @RequestBody CreateBooking req) {
        return service.book(req);
    }

    @GetMapping("/bookings/{id}")
    BookingView booking(@PathVariable("id") Long id) {
        return service.getBooking(id);
    }
}
