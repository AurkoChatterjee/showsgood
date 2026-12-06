package com.showsgood.service;

import com.showsgood.dto.Dto.*;
import com.showsgood.exception.ApiException;
import com.showsgood.model.*;
import com.showsgood.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class BookingService {

    private static final int MAX_SEATS = 8;
    private static final Pattern SEAT = Pattern.compile("^([A-Z])(\\d{1,2})$");

    private final BookingRepository bookings;
    private final ShowtimeRepository showtimes;
    private final BookedSeatRepository bookedSeats;
    private final UserRepository users;
    private final EventRepository events;

    public BookingService(BookingRepository bookings, ShowtimeRepository showtimes,
                          BookedSeatRepository bookedSeats, UserRepository users, EventRepository events) {
        this.bookings = bookings;
        this.showtimes = showtimes;
        this.bookedSeats = bookedSeats;
        this.users = users;
        this.events = events;
    }

    @Transactional
    public BookingView book(String email, BookingRequest req) {
        User user = users.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Please log in again"));
        Showtime show = showtimes.findById(req.showId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Show not found"));
        if (!show.getStartTime().isAfter(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This show has already started");
        }

        List<String> labels = req.seats().stream().map(s -> s.trim().toUpperCase()).distinct().toList();
        if (labels.size() > MAX_SEATS) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You can book up to " + MAX_SEATS + " seats at a time");
        }
        for (String label : labels) {
            checkSeat(label, show);
        }
        Set<String> taken = new HashSet<>(bookedSeats.findLabels(show.getId()));
        for (String label : labels) {
            if (taken.contains(label)) {
                throw new ApiException(HttpStatus.CONFLICT, "Seat " + label + " is already booked. Pick another.");
            }
        }

        String code = "SG" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        Booking booking = new Booking(code, user, show, labels, labels.size() * show.getPrice());
        // flush now so the unique (showtime, seat) constraint rejects a simultaneous double booking
        bookings.saveAndFlush(booking);
        return toView(booking);
    }

    private void checkSeat(String label, Showtime show) {
        Matcher m = SEAT.matcher(label);
        if (!m.matches()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid seat " + label);
        }
        int row = m.group(1).charAt(0) - 'A';
        int num = Integer.parseInt(m.group(2));
        if (row >= show.getSeatRows() || num < 1 || num > show.getSeatsPerRow()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Seat " + label + " does not exist for this show");
        }
    }

    @Transactional(readOnly = true)
    public List<BookingView> mine(String email) {
        return bookings.findByUserEmailOrderByCreatedAtDesc(email).stream().map(this::toView).toList();
    }

    @Transactional
    public BookingView cancel(String email, Long id) {
        Booking b = bookings.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Booking not found"));
        if (!b.getUser().getEmail().equals(email)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Booking not found");
        }
        if (b.getStatus() == BookingStatus.CANCELLED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This booking is already cancelled");
        }
        if (!b.getShowtime().getStartTime().isAfter(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You can't cancel a show that has already started");
        }
        b.setStatus(BookingStatus.CANCELLED);
        b.getSeats().clear(); // frees the seats for other people
        return toView(b);
    }

    // ---- admin ----

    @Transactional(readOnly = true)
    public List<BookingView> all() {
        return bookings.findAllByOrderByCreatedAtDesc().stream().map(this::toView).toList();
    }

    @Transactional(readOnly = true)
    public Stats stats() {
        List<Booking> all = bookings.findAll();
        List<Booking> ok = all.stream().filter(b -> b.getStatus() == BookingStatus.CONFIRMED).toList();
        long revenue = ok.stream().mapToLong(Booking::getAmount).sum();

        Map<String, long[]> byEvent = new HashMap<>();
        for (Booking b : ok) {
            long[] t = byEvent.computeIfAbsent(b.getShowtime().getEvent().getTitle(), k -> new long[2]);
            t[0] += b.getSeatLabels().split(",").length;
            t[1] += b.getAmount();
        }
        List<EventStat> top = byEvent.entrySet().stream()
                .map(e -> new EventStat(e.getKey(), e.getValue()[0], e.getValue()[1]))
                .sorted(Comparator.comparingLong(EventStat::revenue).reversed())
                .limit(5).toList();

        return new Stats(ok.size(), all.size() - ok.size(), revenue, users.count(), events.count(),
                showtimes.countByStartTimeAfter(LocalDateTime.now()), top);
    }

    private BookingView toView(Booking b) {
        Showtime s = b.getShowtime();
        Event e = s.getEvent();
        return new BookingView(b.getId(), b.getCode(), b.getStatus().name(), s.getId(), e.getTitle(),
                e.getType().name(), s.getVenue(), s.getCity(), s.getStartTime(),
                b.getSeatLabels().replace(",", ", "), b.getAmount(), b.getCreatedAt(), b.getUser().getName());
    }
}
