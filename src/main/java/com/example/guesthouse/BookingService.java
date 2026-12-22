package com.example.guesthouse;

import com.example.guesthouse.Dtos.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BookingService {
    private final RoomNightRepository roomNights;
    private final BookingRepository bookings;

    BookingService(RoomNightRepository roomNights, BookingRepository bookings) {
        this.roomNights = roomNights;
        this.bookings = bookings;
    }

    public RoomNightView create(CreateRoomNight req) {
        RoomNight r = new RoomNight();
        r.guestHouse = req.guestHouse().trim();
        r.roomType = req.roomType().trim();
        r.night = req.night();
        r.checkInTime = req.checkInTime();
        r.totalRooms = req.rooms();
        r.remainingRooms = req.rooms();
        return RoomNightView.of(roomNights.saveAndFlush(r));
    }

    public BookingView book(CreateBooking req) {
        boolean reserved = roomNights.reserve(req.roomNightId(), req.rooms()) == 1;
        RoomNight night = find(req.roomNightId());
        if (!reserved) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Only " + night.remainingRooms + " room(s) remaining");
        }
        Booking b = new Booking();
        b.roomNight = night;
        b.devoteeName = req.devoteeName().trim();
        b.phone = req.phone();
        b.rooms = req.rooms();
        return BookingView.of(bookings.saveAndFlush(b));
    }

    @Transactional(readOnly = true)
    public RoomNightView getRoomNight(Long id) {
        return RoomNightView.of(find(id));
    }

    @Transactional(readOnly = true)
    public BookingView getBooking(Long id) {
        return bookings.findById(id).map(BookingView::of)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Booking not found"));
    }

    private RoomNight find(Long id) {
        return roomNights.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Room type night not found"));
    }
}
