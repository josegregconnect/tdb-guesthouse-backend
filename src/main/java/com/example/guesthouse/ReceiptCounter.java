package com.example.guesthouse;

import jakarta.persistence.*;

/** Last receipt number used by one guest house in one financial year. */
@Entity
public class ReceiptCounter {
    @Id
    String id;        // for example SNG/2026-27
    int lastNumber;
}
