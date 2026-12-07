package com.stadiumvisualizer.backend.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stadiumvisualizer.backend.dto.TierConfig;
import com.stadiumvisualizer.backend.dto.VenueConfig;
import com.stadiumvisualizer.backend.entity.Seat;
import com.stadiumvisualizer.backend.entity.Venue;
import com.stadiumvisualizer.backend.repository.SeatRepository;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Service
public class SeatGenerationService {

    private static final int MAX_TIERS = 20;
    private static final int MAX_ROWS = 26;
    private static final int MAX_SEATS_PER_ROW = 200;
    private static final int MAX_TOTAL_SEATS = 50000;

    private final SeatRepository seatRepository;
    private final JsonMapper jsonMapper;

    public SeatGenerationService(SeatRepository seatRepository, JsonMapper jsonMapper) {
        this.seatRepository = seatRepository;
        this.jsonMapper = jsonMapper;
    }

    @Transactional
    public int generateSeats(Venue venue) {
        VenueConfig config = readConfig(venue.getConfigJson());
        List<Seat> seats = buildSeats(venue, config);
        seatRepository.saveAll(seats);
        return seats.size();
    }

    private VenueConfig readConfig(String json) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("Venue has no config");
        }

        VenueConfig config;
        try {
            config = jsonMapper.readValue(json, VenueConfig.class);
        } catch (JacksonException e) {
            throw new IllegalArgumentException("Venue config is not valid JSON");
        }

        if (config == null || config.getTiers() == null || config.getTiers().isEmpty()) {
            throw new IllegalArgumentException("Venue config must contain at least one tier");
        }
        return config;
    }

    private List<Seat> buildSeats(Venue venue, VenueConfig config) {
        List<TierConfig> tiers = config.getTiers();
        if (tiers.size() > MAX_TIERS) {
            throw new IllegalArgumentException("Venue config has more than " + MAX_TIERS + " tiers");
        }

        Set<String> tierNames = new HashSet<>();
        List<Seat> seats = new ArrayList<>();

        for (TierConfig tier : tiers) {
            if (tier == null || tier.getName() == null || tier.getName().isBlank()) {
                throw new IllegalArgumentException("Every tier needs a name");
            }
            String tierName = tier.getName().trim();
            if (!tierNames.add(tierName.toLowerCase())) {
                throw new IllegalArgumentException("Duplicate tier name: " + tierName);
            }

            Integer rows = tier.getRows();
            if (rows == null || rows < 1 || rows > MAX_ROWS) {
                throw new IllegalArgumentException(
                        "Tier " + tierName + ": rows must be between 1 and " + MAX_ROWS);
            }

            Integer seatsPerRow = tier.getSeatsPerRow();
            if (seatsPerRow == null || seatsPerRow < 1 || seatsPerRow > MAX_SEATS_PER_ROW) {
                throw new IllegalArgumentException(
                        "Tier " + tierName + ": seatsPerRow must be between 1 and " + MAX_SEATS_PER_ROW);
            }

            String category = "standard";
            if (tier.getPriceCategory() != null && !tier.getPriceCategory().isBlank()) {
                category = tier.getPriceCategory().trim();
            }

            for (int r = 0; r < rows; r++) {
                String rowLabel = String.valueOf((char) ('A' + r));
                for (int number = 1; number <= seatsPerRow; number++) {
                    Seat seat = new Seat();
                    seat.setVenue(venue);
                    seat.setTier(tierName);
                    seat.setRowLabel(rowLabel);
                    seat.setSeatNumber(number);
                    seat.setPriceCategory(category);
                    seats.add(seat);

                    if (seats.size() > MAX_TOTAL_SEATS) {
                        throw new IllegalArgumentException(
                                "Venue config has more than " + MAX_TOTAL_SEATS + " seats");
                    }
                }
            }
        }
        return seats;
    }
}