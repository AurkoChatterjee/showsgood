package com.showsgood.controller;

import com.showsgood.dto.Dto.*;
import com.showsgood.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookings;

    public BookingController(BookingService bookings) {
        this.bookings = bookings;
    }

    @PostMapping
    public BookingView book(Authentication auth, @Valid @RequestBody BookingRequest req) {
        return bookings.book(auth.getName(), req);
    }

    @GetMapping("/my")
    public List<BookingView> mine(Authentication auth) {
        return bookings.mine(auth.getName());
    }

    @PostMapping("/{id}/cancel")
    public BookingView cancel(Authentication auth, @PathVariable Long id) {
        return bookings.cancel(auth.getName(), id);
    }
}
