package com.showsgood.config;

import com.showsgood.dto.Dto.BookingRequest;
import com.showsgood.model.*;
import com.showsgood.repository.*;
import com.showsgood.service.BookingService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Fills an empty database with demo accounts, titles and showtimes on first run. */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final String[] CITIES = {"Bhopal", "Mumbai", "Delhi", "Bengaluru", "Kolkata"};
    private static final Map<String, String[]> CINEMAS = Map.of(
            "Bhopal", new String[]{"Lakeview Cinemas", "Upper Lake Multiplex"},
            "Mumbai", new String[]{"Marine Drive Screens", "Bandra Cine Hall"},
            "Delhi", new String[]{"Connaught Cineplex", "Saket Screens"},
            "Bengaluru", new String[]{"Indiranagar Cinemas", "Koramangala Multiplex"},
            "Kolkata", new String[]{"Park Street Cinemas", "Salt Lake Screens"});

    private final UserRepository users;
    private final EventRepository events;
    private final ShowtimeRepository showtimes;
    private final PasswordEncoder encoder;
    private final BookingService bookingService;

    public DataSeeder(UserRepository users, EventRepository events, ShowtimeRepository showtimes,
                      PasswordEncoder encoder, BookingService bookingService) {
        this.users = users;
        this.events = events;
        this.showtimes = showtimes;
        this.encoder = encoder;
        this.bookingService = bookingService;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) return;

        users.save(new User("Admin", "admin@showsgood.com", encoder.encode("Admin@123"), Role.ADMIN));
        users.save(new User("Demo User", "demo@showsgood.com", encoder.encode("Demo@123"), Role.USER));

        List<Event> movies = events.saveAll(List.of(
                movie("Midnight Local", "Thriller", "Hindi", 138, "UA", 8.1,
                        "A night-shift ticket collector on the last suburban train notices the same passenger boarding at every station."),
                movie("The Last Monsoon", "Drama", "Hindi", 152, "UA", 8.4,
                        "Three generations of a Bhopal family gather one final time before the old house by the lake is sold."),
                movie("Orbit Nine", "Sci-Fi", "English", 126, "UA", 7.9,
                        "A salvage crew finds a silent station orbiting the ninth moon of a dying gas giant."),
                movie("Chai & Chaos", "Comedy", "Hindi", 121, "U", 7.4,
                        "A tea stall owner's wedding planning goes sideways when both families show up a day early."),
                movie("Kolkata Nights", "Romance", "Bengali", 134, "UA", 8.0,
                        "Two strangers keep missing each other across one monsoon week in North Kolkata."),
                movie("Ironclad Dawn", "Action", "English", 144, "A", 7.6,
                        "A retired bridge engineer has six hours to stop a convoy from crossing a condemned span.")));

        List<Event> concerts = events.saveAll(List.of(
                concert("Neon Raga Live", "Fusion", 150, "The Neon Ragas", 8.6,
                        "Classical ragas rebuilt on synthesisers, a tabla rig and a full light show."),
                concert("Monsoon Sessions", "Indie", 120, "Meera & the Strings", 8.2,
                        "An unplugged evening of original songs written during three rainy seasons."),
                concert("Bass Cathedral", "Electronic", 180, "DJ Parallax", 7.8,
                        "Three hours of deep house and drum and bass under a wall of speakers."),
                concert("Sufi Under Stars", "Sufi", 135, "Qawwal Collective", 8.9,
                        "An open-air qawwali night with the full ensemble, from slow openers to the late finale.")));

        LocalDate today = LocalDate.now();

        int m = 0;
        for (Event e : movies) {
            for (int c = 0; c < 3; c++) {
                String city = CITIES[(m + c) % CITIES.length];
                String[] halls = CINEMAS.get(city);
                for (int d = 0; d < 5; d++) {
                    showtimes.save(new Showtime(e, halls[d % 2], city, today.plusDays(d).atTime(14, 30), 220 + c * 40, 8, 12));
                    showtimes.save(new Showtime(e, halls[(d + 1) % 2], city, today.plusDays(d).atTime(19, 45), 260 + c * 40, 8, 12));
                }
            }
            m++;
        }

        int k = 0;
        for (Event e : concerts) {
            for (int c = 0; c < 2; c++) {
                String city = CITIES[(k + c * 2) % CITIES.length];
                for (int d : new int[]{3, 6}) {
                    showtimes.save(new Showtime(e, city + " Open Arena", city,
                            today.plusDays(d + c).atTime(19, 0), 1200 + k * 400, 10, 16));
                }
            }
            k++;
        }

        // A few taken seats so the seat map doesn't look empty on first run.
        List<Event> all = events.findAll();
        for (Event e : all) {
            showtimes.findByEventIdAndStartTimeAfterOrderByStartTime(e.getId(), LocalDateTime.now())
                    .stream().findFirst().ifPresent(s ->
                            bookingService.book("demo@showsgood.com", new BookingRequest(s.getId(), List.of("D5", "D6", "D7"))));
        }
    }

    private Event movie(String title, String genre, String lang, int mins, String cert, double rating, String desc) {
        return new Event(title, EventType.MOVIE, desc, genre, lang, mins, cert, null, null, rating);
    }

    private Event concert(String title, String genre, int mins, String artist, double rating, String desc) {
        return new Event(title, EventType.CONCERT, desc, genre, "Live", mins, "All ages", artist, null, rating);
    }
}
