package com.showsgood.repository;

import com.showsgood.model.Showtime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {

    List<Showtime> findByEventIdAndStartTimeAfterOrderByStartTime(Long eventId, LocalDateTime after);

    long countByStartTimeAfter(LocalDateTime after);

    @Query("select distinct s.city from Showtime s order by s.city")
    List<String> findCities();

    @Query("select distinct s.event.id from Showtime s where s.city = :city and s.startTime > :now")
    List<Long> findEventIdsByCity(@Param("city") String city, @Param("now") LocalDateTime now);
}
