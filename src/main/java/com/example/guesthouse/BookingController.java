package com.example.guesthouse;

import com.example.guesthouse.Dtos.*;
import jakarta.validation.Valid;
import org.springframework.dao.*;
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
    BookingView book(@RequestHeader(value = "Idempotency-Key", required = false) String key,
            @Valid @RequestBody CreateBooking req) {
        if (key == null || key.isBlank() || key.length() > 100) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Idempotency-Key header is required (1 to 100 characters)");
        }
        var earlier = service.replay(key, req);
        if (earlier.isPresent()) {
            return earlier.get();
        }
        for (int attempt = 1; ; attempt++) {
            try {
                return service.book(key, req);
            } catch (RuntimeException e) {
                // A simultaneous resend may have won; our transaction has rolled back.
                var winner = service.replay(key, req);
                if (winner.isPresent()) {
                    return winner.get();
                }
                // Two first bookings of a year can both try to create the counter.
                boolean clash = e instanceof DataIntegrityViolationException
                        || e instanceof ConcurrencyFailureException;
                if (!clash || attempt == 5) {
                    throw e;
                }
            }
        }
    }

    @PostMapping("/bookings/{id}/cancel")
    BookingView cancel(@PathVariable("id") Long id) {
        return service.cancel(id);
    }

    @GetMapping("/bookings/{id}")
    BookingView booking(@PathVariable("id") Long id) {
        return service.getBooking(id);
    }
}
