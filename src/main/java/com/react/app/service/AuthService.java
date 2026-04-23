package com.react.app.service;

import com.react.app.dto.AuthResponse;
import com.react.app.dto.LoginRequest;
import com.react.app.dto.SignupRequest;
import com.react.app.entity.Location;
import com.react.app.entity.User;
import com.react.app.exception.ResourceNotFoundException;
import com.react.app.repository.LocationRepository;
import com.react.app.repository.UserRepository;
import com.react.app.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final LocationRepository locationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse signup(SignupRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new RuntimeException("Email already registered: " + req.getEmail());
        }
        if (userRepository.existsByEmployeeId(req.getEmployeeId())) {
            throw new RuntimeException("Employee id already in use: " + req.getEmployeeId());
        }

        Location location = locationRepository.findById(req.getLocationId())
                .orElseThrow(() -> new ResourceNotFoundException("Location not found: " + req.getLocationId()));

        // Accept ADMIN or USER from the request. Anything else (or null) becomes USER.
        // This is the simplest way to support admin signup from the frontend.
        String role = "ADMIN".equals(req.getRole()) ? "ADMIN" : "USER";

        User user = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .employeeId(req.getEmployeeId())
                .role(role)
                .location(location)
                .build();

        user = userRepository.save(user);

        String token = jwtService.generateToken(user.getEmail(), user.getRole());
        return new AuthResponse(token, user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    public AuthResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));

        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + req.getEmail()));

        String token = jwtService.generateToken(user.getEmail(), user.getRole());
        return new AuthResponse(token, user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
