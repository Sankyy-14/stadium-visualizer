package com.stadiumvisualizer.backend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.stadiumvisualizer.backend.entity.Booking;
import com.stadiumvisualizer.backend.entity.Event;
import com.stadiumvisualizer.backend.entity.Seat;
import com.stadiumvisualizer.backend.entity.User;
import com.stadiumvisualizer.backend.entity.Venue;
import com.stadiumvisualizer.backend.repository.BookingRepository;
import com.stadiumvisualizer.backend.repository.EventRepository;
import com.stadiumvisualizer.backend.repository.SeatRepository;
import com.stadiumvisualizer.backend.repository.UserRepository;
import com.stadiumvisualizer.backend.repository.VenueRepository;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BookingRulesTest {

    @Autowired
    private VenueRepository venueRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private BookingRepository bookingRepository;

    private User user;
    private Venue venue;
    private Event event;
    private Seat seat;

    @BeforeEach
    void setUp() {
        venue = new Venue();
        venue.setName("Test Hall");
        venue.setType("cinema");
        venue.setCity("Lucknow");
        venue.setConfigJson("{}");
        venue = venueRepository.save(venue);

        user = new User();
        user.setName("Test User");
        user.setEmail("rules@example.com");
        user.setPasswordHash("not-a-real-hash");
        user.setRole("CUSTOMER");
        user = userRepository.save(user);

        event = createEvent("Movie Night");
        seat = createSeat(1);
    }

    @Test
    void sameSeatCannotBeBookedTwiceForTheSameEvent() {
        bookingRepository.saveAndFlush(createBooking(event, seat));

        assertThatThrownBy(() -> bookingRepository.saveAndFlush(createBooking(event, seat)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void sameSeatCanBeBookedForDifferentEvents() {
        Event otherEvent = createEvent("Late Show");

        bookingRepository.saveAndFlush(createBooking(event, seat));
        bookingRepository.saveAndFlush(createBooking(otherEvent, seat));

        assertThat(bookingRepository.findByEventId(event.getId())).hasSize(1);
        assertThat(bookingRepository.findByEventId(otherEvent.getId())).hasSize(1);
    }

    @Test
    void differentSeatsCanBeBookedForTheSameEvent() {
        Seat secondSeat = createSeat(2);

        bookingRepository.saveAndFlush(createBooking(event, seat));
        bookingRepository.saveAndFlush(createBooking(event, secondSeat));

        assertThat(bookingRepository.findByEventId(event.getId())).hasSize(2);
    }

    private Event createEvent(String title) {
        Event newEvent = new Event();
        newEvent.setVenue(venue);
        newEvent.setTitle(title);
        newEvent.setStartTime(LocalDateTime.of(2027, 1, 10, 18, 30));
        newEvent.setBasePrice(new BigDecimal("250.00"));
        return eventRepository.save(newEvent);
    }

    private Seat createSeat(int number) {
        Seat newSeat = new Seat();
        newSeat.setVenue(venue);
        newSeat.setTier("Gold");
        newSeat.setRowLabel("A");
        newSeat.setSeatNumber(number);
        newSeat.setPriceCategory("premium");
        return seatRepository.save(newSeat);
    }

    private Booking createBooking(Event forEvent, Seat forSeat) {
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setEvent(forEvent);
        booking.setSeat(forSeat);
        booking.setStatus("CONFIRMED");
        booking.setCreatedAt(LocalDateTime.now());
        return booking;
    }
}