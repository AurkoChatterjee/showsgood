package com.showsgood.dto;

import com.showsgood.model.EventType;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

/** Request and response shapes for the REST API. */
public class Dto {

    public record RegisterRequest(
            @NotBlank(message = "Name is required") String name,
            @NotBlank(message = "Email is required") @Email(message = "Enter a valid email") String email,
            @NotBlank @Size(min = 6, message = "Password must be at least 6 characters") String password) {}

    public record LoginRequest(
            @NotBlank(message = "Email is required") String email,
            @NotBlank(message = "Password is required") String password) {}

    public record AuthResponse(String token, String name, String email, String role) {}

    public record EventRequest(
            @NotBlank(message = "Title is required") String title,
            @NotNull(message = "Type is required") EventType type,
            String description, String genre, String language,
            @Min(value = 1, message = "Duration must be positive") Integer durationMins,
            String certificate, String artist, String imageUrl,
            @DecimalMin("0") @DecimalMax("10") Double rating) {}

    public record ShowRequest(
            @NotNull(message = "Pick an event") Long eventId,
            @NotBlank(message = "Venue is required") String venue,
            @NotBlank(message = "City is required") String city,
            @NotNull(message = "Start time is required") LocalDateTime startTime,
            @Min(value = 1, message = "Price must be at least 1") int price,
            @Min(value = 1, message = "Rows must be 1 to 26") @Max(value = 26, message = "Rows must be 1 to 26") int seatRows,
            @Min(value = 1, message = "Seats per row must be 1 to 40") @Max(value = 40, message = "Seats per row must be 1 to 40") int seatsPerRow) {}

    public record ShowView(Long id, Long eventId, String eventTitle, String eventType, String venue,
                           String city, LocalDateTime startTime, int price, int seatRows,
                           int seatsPerRow, int seatsLeft) {}

    public record ShowDetail(ShowView show, List<String> bookedSeats) {}

    public record BookingRequest(
            @NotNull(message = "Show is required") Long showId,
            @NotEmpty(message = "Pick at least one seat") List<String> seats) {}

    public record BookingView(Long id, String code, String status, Long showId, String eventTitle,
                              String eventType, String venue, String city, LocalDateTime startTime,
                              String seats, int amount, LocalDateTime bookedAt, String userName) {}

    public record EventStat(String title, long tickets, long revenue) {}

    public record Stats(long confirmed, long cancelled, long revenue, long users, long events,
                        long upcomingShows, List<EventStat> topEvents) {}
}
