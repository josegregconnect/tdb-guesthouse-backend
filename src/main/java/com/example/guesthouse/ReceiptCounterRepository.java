package com.example.guesthouse;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ReceiptCounterRepository extends JpaRepository<ReceiptCounter, String> {
    // Locks the row until the booking commits, so no two bookings get the same number.
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update ReceiptCounter c set c.lastNumber = c.lastNumber + 1 where c.id = :id")
    int increment(@Param("id") String id);

    // A plain insert: fails, never overwrites, if another booking created the row first.
    @Modifying
    @Query(value = "insert into receipt_counter (id, last_number) values (:id, 1)", nativeQuery = true)
    void start(@Param("id") String id);

    @Query("select c.lastNumber from ReceiptCounter c where c.id = :id")
    int current(@Param("id") String id);
}
