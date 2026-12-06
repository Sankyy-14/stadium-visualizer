package com.stadiumvisualizer.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stadiumvisualizer.backend.entity.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByEventId(Long eventId);
}