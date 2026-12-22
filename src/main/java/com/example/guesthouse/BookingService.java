package com.example.guesthouse;

import com.example.guesthouse.Dtos.*;
import java.time.*;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BookingService {
    private final RoomNightRepository roomNights;
    private final BookingRepository bookings;

    private final ReceiptNumbers receipts;
    private final Clock clock;

    BookingService(RoomNightRepository roomNights, BookingRepository bookings,
            ReceiptNumbers receipts, Clock clock) {
        this.receipts = receipts;
        this.clock = clock;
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

    public BookingView book(String key, CreateBooking req) {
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
        b.idempotencyKey = key;
        b.receiptNumber = receipts.next(night.guestHouse);
        return BookingView.of(bookings.saveAndFlush(b));
    }

    /** The booking already made with this key, if any. */
    @Transactional(readOnly = true)
    public Optional<BookingView> replay(String key, CreateBooking req) {
        return bookings.findByIdempotencyKey(key).map(b -> {
            boolean same = b.roomNight.id.equals(req.roomNightId())
                    && b.devoteeName.equals(req.devoteeName().trim())
                    && b.phone.equals(req.phone())
                    && b.rooms == req.rooms();
            if (!same) {
                throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                        "Idempotency-Key was already used for a different request");
            }
            return BookingView.of(b);
        });
    }

    public BookingView cancel(Long id) {
        Booking b = bookings.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Booking not found"));
        if (b.status == Booking.Status.CANCELLED) {
            return BookingView.of(b);
        }
        LocalDateTime checkIn = LocalDateTime.of(b.roomNight.night, b.roomNight.checkInTime);
        if (!LocalDateTime.now(clock).isBefore(checkIn)) {
            throw new ApiException(HttpStatus.CONFLICT, "Check-in time has passed");
        }
        if (bookings.changeStatus(id, Booking.Status.BOOKED, Booking.Status.CANCELLED) == 1) {
            roomNights.release(b.roomNight.id, b.rooms);
        }
        return getBooking(id);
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
