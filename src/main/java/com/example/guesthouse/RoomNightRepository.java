package com.example.guesthouse;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface RoomNightRepository extends JpaRepository<RoomNight, Long> {
    // Check and decrement in one statement, so concurrent requests cannot overbook.
    @Modifying(clearAutomatically = true)
    @Query("update RoomNight r set r.remainingRooms = r.remainingRooms - :rooms "
         + "where r.id = :id and r.remainingRooms >= :rooms")
    int reserve(@Param("id") Long id, @Param("rooms") int rooms);

    @Modifying(clearAutomatically = true)
    @Query("update RoomNight r set r.remainingRooms = r.remainingRooms + :rooms where r.id = :id")
    void release(@Param("id") Long id, @Param("rooms") int rooms);
}
