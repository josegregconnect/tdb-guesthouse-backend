package com.example.guesthouse;

import jakarta.persistence.*;

@Entity
public class Booking {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @ManyToOne(optional = false)
    RoomNight roomNight;
    String devoteeName;
    String phone;
    int rooms;
    @Column(unique = true, nullable = false)
    String receiptNumber;
    @Enumerated(EnumType.STRING)
    Status status = Status.BOOKED;
    @Column(unique = true, nullable = false, length = 100)
    String idempotencyKey;

    public enum Status { BOOKED, CANCELLED }
}
