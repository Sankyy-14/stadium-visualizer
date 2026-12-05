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

import com.stadiumvisualizer.backend.entity.Seat;
import com.stadiumvisualizer.backend.entity.Venue;
import com.stadiumvisualizer.backend.repository.SeatRepository;
import com.stadiumvisualizer.backend.repository.VenueRepository;

@RestController
@RequestMapping("/venues/{venueId}/seats")
public class SeatController {

    private final SeatRepository seatRepository;
    private final VenueRepository venueRepository;

    public SeatController(SeatRepository seatRepository, VenueRepository venueRepository) {
        this.seatRepository = seatRepository;
        this.venueRepository = venueRepository;
    }

    @GetMapping
    public ResponseEntity<List<Seat>> getSeats(@PathVariable Long venueId) {
        if (!venueRepository.existsById(venueId)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(seatRepository.findByVenueId(venueId));
    }

    @PostMapping
    public ResponseEntity<Seat> createSeat(@PathVariable Long venueId, @RequestBody Seat seat) {
        Optional<Venue> venue = venueRepository.findById(venueId);
        if (venue.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        seat.setVenue(venue.get());
        return ResponseEntity.ok(seatRepository.save(seat));
    }
}