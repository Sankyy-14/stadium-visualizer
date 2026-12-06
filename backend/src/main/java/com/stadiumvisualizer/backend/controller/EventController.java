package com.stadiumvisualizer.backend.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stadiumvisualizer.backend.entity.Event;
import com.stadiumvisualizer.backend.entity.Venue;
import com.stadiumvisualizer.backend.repository.EventRepository;
import com.stadiumvisualizer.backend.repository.VenueRepository;

@RestController
@RequestMapping("/venues/{venueId}/events")
public class EventController {

    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;

    public EventController(EventRepository eventRepository, VenueRepository venueRepository) {
        this.eventRepository = eventRepository;
        this.venueRepository = venueRepository;
    }

    @GetMapping
    public ResponseEntity<List<Event>> getEvents(@PathVariable Long venueId) {
        if (!venueRepository.existsById(venueId)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(eventRepository.findByVenueId(venueId));
    }

    @PostMapping
    public ResponseEntity<Event> createEvent(@PathVariable Long venueId, @RequestBody Event event) {
        Optional<Venue> venue = venueRepository.findById(venueId);
        if (venue.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        event.setVenue(venue.get());
        return ResponseEntity.ok(eventRepository.save(event));
    }
}