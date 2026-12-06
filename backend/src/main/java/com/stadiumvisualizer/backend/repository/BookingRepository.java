package com.stadiumvisualizer.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stadiumvisualizer.backend.entity.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {
}