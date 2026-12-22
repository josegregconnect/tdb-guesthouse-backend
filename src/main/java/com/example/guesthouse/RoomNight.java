package com.example.guesthouse;

import jakarta.persistence.*;
import java.time.*;

/** One room type on one night. */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"guestHouse", "roomType", "night"}))
public class RoomNight {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String guestHouse;
    String roomType;
    LocalDate night;
    LocalTime checkInTime;
    int totalRooms;
    int remainingRooms;
}
