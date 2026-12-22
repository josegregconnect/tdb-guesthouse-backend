package com.example.guesthouse;

import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByIdempotencyKey(String idempotencyKey);

    // Only one concurrent cancel can change the status, so rooms are released once.
    @Modifying(clearAutomatically = true)
    @Query("update Booking b set b.status = :to where b.id = :id and b.status = :from")
    int changeStatus(@Param("id") Long id, @Param("from") Booking.Status from,
            @Param("to") Booking.Status to);
}
