package com.showsgood.model;

import jakarta.persistence.*;

/**
 * One row per held seat. The unique constraint on (showtime, label) is what stops
 * two people from booking the same seat, even if their requests arrive together.
 */
@Entity
@Table(name = "booked_seats",
        uniqueConstraints = @UniqueConstraint(columnNames = {"showtime_id", "label"}))
public class BookedSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    @ManyToOne(optional = false)
    @JoinColumn(name = "showtime_id")
    private Showtime showtime;

    @Column(nullable = false, length = 8)
    private String label;

    public BookedSeat() {}

    public BookedSeat(Booking booking, Showtime showtime, String label) {
        this.booking = booking;
        this.showtime = showtime;
        this.label = label;
    }

    public String getLabel() { return label; }
}
