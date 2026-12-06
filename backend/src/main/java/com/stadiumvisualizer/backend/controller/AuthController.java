package com.stadiumvisualizer.backend.controller;

import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stadiumvisualizer.backend.dto.LoginRequest;
import com.stadiumvisualizer.backend.dto.LoginResponse;
import com.stadiumvisualizer.backend.dto.SignupRequest;
import com.stadiumvisualizer.backend.entity.User;
import com.stadiumvisualizer.backend.repository.UserRepository;
import com.stadiumvisualizer.backend.security.JwtService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/signup")
    public ResponseEntity<Object> signup(@RequestBody SignupRequest request) {
        boolean missingName = request.getName() == null || request.getName().isBlank();
        boolean missingEmail = request.getEmail() == null || request.getEmail().isBlank();
        boolean badPassword = request.getPassword() == null || request.getPassword().length() < 8;
        if (missingName || missingEmail || badPassword) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Name, email and a password of at least 8 characters are required");
        }

        String email = request.getEmail().trim().toLowerCase();
        if (userRepository.findByEmail(email).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email is already registered");
        }

        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole("CUSTOMER");

        try {
            User saved = userRepository.save(user);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email is already registered");
        }
    }

    @PostMapping("/login")
    public ResponseEntity<Object> login(@RequestBody LoginRequest request) {
        if (request.getEmail() == null || request.getPassword() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Email and password are required");
        }

        String email = request.getEmail().trim().toLowerCase();
        Optional<User> user = userRepository.findByEmail(email);
        if (user.isEmpty()
                || !passwordEncoder.matches(request.getPassword(), user.get().getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid email or password");
        }

        String token = jwtService.createToken(user.get());
        return ResponseEntity.ok(new LoginResponse(token));
    }
}