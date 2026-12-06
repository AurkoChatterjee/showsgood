package com.showsgood.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_code", nullable = false, unique = true)
    private String code;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "showtime_id")
    private Showtime showtime;

    /** Comma separated, kept for display after a cancellation removes the seat rows. */
    @Column(name = "seat_labels", nullable = false)
    private String seatLabels;

    @Column(nullable = false)
    private int amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.CONFIRMED;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BookedSeat> seats = new ArrayList<>();

    public Booking() {}

    public Booking(String code, User user, Showtime showtime, List<String> labels, int amount) {
        this.code = code;
        this.user = user;
        this.showtime = showtime;
        this.seatLabels = String.join(",", labels);
        this.amount = amount;
        labels.forEach(l -> seats.add(new BookedSeat(this, showtime, l)));
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public User getUser() { return user; }
    public Showtime getShowtime() { return showtime; }
    public String getSeatLabels() { return seatLabels; }
    public int getAmount() { return amount; }
    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<BookedSeat> getSeats() { return seats; }
}
