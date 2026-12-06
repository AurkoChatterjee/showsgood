package com.showsgood.repository;

import com.showsgood.model.BookedSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface BookedSeatRepository extends JpaRepository<BookedSeat, Long> {

    @Query("select b.label from BookedSeat b where b.showtime.id = :showId")
    List<String> findLabels(@Param("showId") Long showId);

    long countByShowtimeId(Long showtimeId);
}
