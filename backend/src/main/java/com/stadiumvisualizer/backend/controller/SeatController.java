package com.stadiumvisualizer.backend.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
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
import com.stadiumvisualizer.backend.service.SeatGenerationService;

@RestController
@RequestMapping("/venues/{venueId}/seats")
public class SeatController {

    private final SeatRepository seatRepository;
    private final VenueRepository venueRepository;
    private final SeatGenerationService seatGenerationService;

    public SeatController(SeatRepository seatRepository,
            VenueRepository venueRepository,
            SeatGenerationService seatGenerationService) {
        this.seatRepository = seatRepository;
        this.venueRepository = venueRepository;
        this.seatGenerationService = seatGenerationService;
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

    @PostMapping("/generate")
    public ResponseEntity<Object> generateSeats(@PathVariable Long venueId) {
        Optional<Venue> venue = venueRepository.findById(venueId);
        if (venue.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Venue not found");
        }

        if (seatRepository.existsByVenueId(venueId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Seats were already generated for this venue");
        }

        try {
            int count = seatGenerationService.generateSeats(venue.get());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("venueId", venueId, "seatsCreated", count));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}