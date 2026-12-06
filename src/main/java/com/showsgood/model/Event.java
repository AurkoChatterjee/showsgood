package com.showsgood.model;

import jakarta.persistence.*;

/** A movie or a concert. Showtimes hang off an event. */
@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventType type;

    @Column(length = 1000)
    private String description;

    private String genre;
    private String language;
    private Integer durationMins;
    private String certificate;
    private String artist;
    private String imageUrl;
    private Double rating;

    @Column(nullable = false)
    private boolean active = true;

    public Event() {}

    public Event(String title, EventType type, String description, String genre, String language,
                 Integer durationMins, String certificate, String artist, String imageUrl, Double rating) {
        this.title = title;
        this.type = type;
        this.description = description;
        this.genre = genre;
        this.language = language;
        this.durationMins = durationMins;
        this.certificate = certificate;
        this.artist = artist;
        this.imageUrl = imageUrl;
        this.rating = rating;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public EventType getType() { return type; }
    public String getDescription() { return description; }
    public String getGenre() { return genre; }
    public String getLanguage() { return language; }
    public Integer getDurationMins() { return durationMins; }
    public String getCertificate() { return certificate; }
    public String getArtist() { return artist; }
    public String getImageUrl() { return imageUrl; }
    public Double getRating() { return rating; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
