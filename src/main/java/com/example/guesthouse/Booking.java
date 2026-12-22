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
}
