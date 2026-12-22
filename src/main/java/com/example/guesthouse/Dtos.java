package com.example.guesthouse;

import jakarta.validation.constraints.*;
import java.time.*;

public final class Dtos {
    private Dtos() {}

    public record CreateRoomNight(
            @NotNull @Pattern(regexp = "[A-Z0-9]{2,10}", message = "must be a code such as SNG")
            String guestHouse,
            @NotBlank @Size(max = 50) String roomType,
            @NotNull @FutureOrPresent LocalDate night,
            @NotNull LocalTime checkInTime,
            @NotNull @Positive Integer rooms) {}

    public record CreateBooking(
            @NotNull Long roomNightId,
            @NotBlank @Size(max = 100) String devoteeName,
            @NotNull @Pattern(regexp = "\\+?[0-9]{10,15}", message = "must be 10 to 15 digits") String phone,
            @NotNull @Positive Integer rooms) {}

    public record RoomNightView(Long id, String guestHouse, String roomType, LocalDate night,
            LocalTime checkInTime, int totalRooms, int remainingRooms) {
        static RoomNightView of(RoomNight r) {
            return new RoomNightView(r.id, r.guestHouse, r.roomType, r.night,
                    r.checkInTime, r.totalRooms, r.remainingRooms);
        }
    }

    public record BookingView(Long id, Long roomNightId, String devoteeName, String phone, int rooms,
            Booking.Status status, String receiptNumber) {
        static BookingView of(Booking b) {
            return new BookingView(b.id, b.roomNight.id, b.devoteeName, b.phone, b.rooms, b.status, b.receiptNumber);
        }
    }
}
