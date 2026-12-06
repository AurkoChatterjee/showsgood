package com.showsgood.controller;

import com.showsgood.dto.Dto.*;
import com.showsgood.model.Event;
import com.showsgood.service.BookingService;
import com.showsgood.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final CatalogService catalog;
    private final BookingService bookings;

    public AdminController(CatalogService catalog, BookingService bookings) {
        this.catalog = catalog;
        this.bookings = bookings;
    }

    @GetMapping("/stats")
    public Stats stats() {
        return bookings.stats();
    }

    @GetMapping("/bookings")
    public List<BookingView> bookings() {
        return bookings.all();
    }

    @PostMapping("/events")
    public Event createEvent(@Valid @RequestBody EventRequest r) {
        return catalog.createEvent(r);
    }

    @DeleteMapping("/events/{id}")
    public Map<String, String> removeEvent(@PathVariable Long id) {
        catalog.deactivateEvent(id);
        return Map.of("status", "removed");
    }

    @PostMapping("/shows")
    public ShowView createShow(@Valid @RequestBody ShowRequest r) {
        return catalog.createShow(r);
    }
}
