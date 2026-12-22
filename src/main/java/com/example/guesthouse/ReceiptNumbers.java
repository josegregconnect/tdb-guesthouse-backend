package com.example.guesthouse;

import java.time.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.*;

@Component
public class ReceiptNumbers {
    private final ReceiptCounterRepository counters;
    private final Clock clock;

    ReceiptNumbers(ReceiptCounterRepository counters, Clock clock) {
        this.counters = counters;
        this.clock = clock;
    }

    // Must run inside the booking transaction: a failed booking then leaves no gap.
    @Transactional(propagation = Propagation.MANDATORY)
    public String next(String guestHouse) {
        LocalDate today = LocalDate.now(clock);
        int start = today.getMonthValue() >= 4 ? today.getYear() : today.getYear() - 1;
        String id = "%s/%d-%02d".formatted(guestHouse, start, (start + 1) % 100);
        if (counters.increment(id) == 0) {
            counters.start(id);
        }
        return "%s/%06d".formatted(id, counters.current(id));
    }
}
