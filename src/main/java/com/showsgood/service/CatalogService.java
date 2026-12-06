package com.showsgood.service;

import com.showsgood.dto.Dto.*;
import com.showsgood.exception.ApiException;
import com.showsgood.model.Event;
import com.showsgood.model.EventType;
import com.showsgood.model.Showtime;
import com.showsgood.repository.BookedSeatRepository;
import com.showsgood.repository.EventRepository;
import com.showsgood.repository.ShowtimeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class CatalogService {

    private final EventRepository events;
    private final ShowtimeRepository showtimes;
    private final BookedSeatRepository bookedSeats;

    public CatalogService(EventRepository events, ShowtimeRepository showtimes, BookedSeatRepository bookedSeats) {
        this.events = events;
        this.showtimes = showtimes;
        this.bookedSeats = bookedSeats;
    }

    @Transactional(readOnly = true)
    public List<Event> search(String type, String city, String q) {
        List<Event> list = events.findByActiveTrueOrderByRatingDesc();

        if (type != null && !type.isBlank()) {
            EventType t;
            try {
                t = EventType.valueOf(type.trim().toUpperCase());
            } catch (IllegalArgumentException ex) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Type must be MOVIE or CONCERT");
            }
            list = list.stream().filter(e -> e.getType() == t).toList();
        }
        if (city != null && !city.isBlank()) {
            Set<Long> ids = new HashSet<>(showtimes.findEventIdsByCity(city, LocalDateTime.now()));
            list = list.stream().filter(e -> ids.contains(e.getId())).toList();
        }
        if (q != null && !q.isBlank()) {
            String k = q.trim().toLowerCase();
            list = list.stream().filter(e -> has(e.getTitle(), k) || has(e.getGenre(), k)
                    || has(e.getArtist(), k) || has(e.getLanguage(), k)).toList();
        }
        return list;
    }

    private boolean has(String s, String k) {
        return s != null && s.toLowerCase().contains(k);
    }

    @Transactional(readOnly = true)
    public Event event(Long id) {
        return events.findById(id).filter(Event::isActive)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found"));
    }

    @Transactional(readOnly = true)
    public List<ShowView> showsFor(Long eventId, String city) {
        return showtimes.findByEventIdAndStartTimeAfterOrderByStartTime(eventId, LocalDateTime.now()).stream()
                .filter(s -> city == null || city.isBlank() || s.getCity().equalsIgnoreCase(city))
                .map(this::view).toList();
    }

    @Transactional(readOnly = true)
    public ShowDetail showDetail(Long showId) {
        Showtime s = showtimes.findById(showId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Show not found"));
        return new ShowDetail(view(s), bookedSeats.findLabels(showId));
    }

    @Transactional(readOnly = true)
    public List<String> cities() {
        return showtimes.findCities();
    }

    public ShowView view(Showtime s) {
        int total = s.getSeatRows() * s.getSeatsPerRow();
        long taken = bookedSeats.countByShowtimeId(s.getId());
        Event e = s.getEvent();
        return new ShowView(s.getId(), e.getId(), e.getTitle(), e.getType().name(), s.getVenue(), s.getCity(),
                s.getStartTime(), s.getPrice(), s.getSeatRows(), s.getSeatsPerRow(), (int) (total - taken));
    }

    // ---- admin ----

    @Transactional
    public Event createEvent(EventRequest r) {
        return events.save(new Event(r.title().trim(), r.type(), r.description(), r.genre(), r.language(),
                r.durationMins(), r.certificate(), r.artist(), blankToNull(r.imageUrl()), r.rating()));
    }

    @Transactional
    public void deactivateEvent(Long id) {
        Event e = events.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found"));
        e.setActive(false);
    }

    @Transactional
    public ShowView createShow(ShowRequest r) {
        Event e = events.findById(r.eventId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found"));
        if (r.startTime().isBefore(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Start time must be in the future");
        }
        Showtime s = showtimes.save(new Showtime(e, r.venue().trim(), r.city().trim(), r.startTime(),
                r.price(), r.seatRows(), r.seatsPerRow()));
        return view(s);
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
