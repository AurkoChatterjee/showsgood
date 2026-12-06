package com.showsgood.controller;

import com.showsgood.dto.Dto.*;
import com.showsgood.model.Event;
import com.showsgood.service.CatalogService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogController {

    private final CatalogService catalog;

    public CatalogController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/events")
    public List<Event> events(@RequestParam(required = false) String type,
                              @RequestParam(required = false) String city,
                              @RequestParam(required = false) String q) {
        return catalog.search(type, city, q);
    }

    @GetMapping("/events/{id}")
    public Event event(@PathVariable Long id) {
        return catalog.event(id);
    }

    @GetMapping("/events/{id}/shows")
    public List<ShowView> shows(@PathVariable Long id, @RequestParam(required = false) String city) {
        return catalog.showsFor(id, city);
    }

    @GetMapping("/shows/{id}")
    public ShowDetail show(@PathVariable Long id) {
        return catalog.showDetail(id);
    }

    @GetMapping("/cities")
    public List<String> cities() {
        return catalog.cities();
    }
}
