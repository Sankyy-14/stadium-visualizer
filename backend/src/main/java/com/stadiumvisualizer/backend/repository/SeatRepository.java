package com.stadiumvisualizer.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stadiumvisualizer.backend.entity.Seat;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByVenueId(Long venueId);

    boolean existsByVenueId(Long venueId);
}