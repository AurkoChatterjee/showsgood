package com.showsgood.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** One screening or one concert night at a venue, with its own seat grid. */
@Entity
@Table(name = "showtimes")
public class Showtime {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "event_id")
    private Event event;

    @Column(nullable = false)
    private String venue;

    @Column(nullable = false)
    private String city;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private int price;

    @Column(name = "seat_rows", nullable = false)
    private int seatRows;

    @Column(name = "seats_per_row", nullable = false)
    private int seatsPerRow;

    public Showtime() {}

    public Showtime(Event event, String venue, String city, LocalDateTime startTime,
                    int price, int seatRows, int seatsPerRow) {
        this.event = event;
        this.venue = venue;
        this.city = city;
        this.startTime = startTime;
        this.price = price;
        this.seatRows = seatRows;
        this.seatsPerRow = seatsPerRow;
    }

    public Long getId() { return id; }
    public Event getEvent() { return event; }
    public String getVenue() { return venue; }
    public String getCity() { return city; }
    public LocalDateTime getStartTime() { return startTime; }
    public int getPrice() { return price; }
    public int getSeatRows() { return seatRows; }
    public int getSeatsPerRow() { return seatsPerRow; }
}
