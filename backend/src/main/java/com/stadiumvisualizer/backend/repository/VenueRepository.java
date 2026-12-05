package com.stadiumvisualizer.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stadiumvisualizer.backend.entity.Venue;

public interface VenueRepository extends JpaRepository<Venue, Long> {
}