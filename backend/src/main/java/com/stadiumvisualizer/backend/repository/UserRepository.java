package com.stadiumvisualizer.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stadiumvisualizer.backend.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
}