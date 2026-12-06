package com.stadiumvisualizer.backend.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stadiumvisualizer.backend.entity.Booking;
import com.stadiumvisualizer.backend.repository.BookingRepository;
import com.stadiumvisualizer.backend.repository.EventRepository;

@RestController
@RequestMapping("/events/{eventId}/taken-seats")
public class TakenSeatController {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;

    public TakenSeatController(BookingRepository bookingRepository, EventRepository eventRepository) {
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
    }

    @GetMapping
    public ResponseEntity<List<Long>> getTakenSeatIds(@PathVariable Long eventId) {
        if (!eventRepository.existsById(eventId)) {
            return ResponseEntity.notFound().build();
        }

        List<Long> seatIds = new ArrayList<>();
        for (Booking booking : bookingRepository.findByEventId(eventId)) {
            seatIds.add(booking.getSeat().getId());
        }
        return ResponseEntity.ok(seatIds);
    }
}