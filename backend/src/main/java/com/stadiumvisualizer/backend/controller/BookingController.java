package com.stadiumvisualizer.backend.controller;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stadiumvisualizer.backend.dto.BookingRequest;
import com.stadiumvisualizer.backend.entity.Booking;
import com.stadiumvisualizer.backend.entity.Event;
import com.stadiumvisualizer.backend.entity.Seat;
import com.stadiumvisualizer.backend.entity.User;
import com.stadiumvisualizer.backend.repository.BookingRepository;
import com.stadiumvisualizer.backend.repository.EventRepository;
import com.stadiumvisualizer.backend.repository.SeatRepository;
import com.stadiumvisualizer.backend.repository.UserRepository;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/bookings")
@SecurityRequirement(name = "bearerAuth")
public class BookingController {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;

    public BookingController(BookingRepository bookingRepository,
                             UserRepository userRepository,
                             EventRepository eventRepository,
                             SeatRepository seatRepository) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.seatRepository = seatRepository;
    }

    @PostMapping
    public ResponseEntity<Object> createBooking(@RequestBody BookingRequest request,
            Authentication authentication) {
        if (request.getEventId() == null || request.getSeatId() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("eventId and seatId are required");
        }

        Long userId = (Long) authentication.getPrincipal();
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not found");
        }

        Optional<Event> event = eventRepository.findById(request.getEventId());
        if (event.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Event not found");
        }

        Optional<Seat> seat = seatRepository.findById(request.getSeatId());
        if (seat.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Seat not found");
        }

        Long seatVenueId = seat.get().getVenue().getId();
        Long eventVenueId = event.get().getVenue().getId();
        if (!seatVenueId.equals(eventVenueId)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Seat does not belong to this event's venue");
        }

        Booking booking = new Booking();
        booking.setUser(user.get());
        booking.setEvent(event.get());
        booking.setSeat(seat.get());
        booking.setStatus("CONFIRMED");
        booking.setCreatedAt(LocalDateTime.now());

        try {
            Booking saved = bookingRepository.save(booking);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Seat is already booked for this event");
        }
    }
}