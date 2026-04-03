package com.example.FinAdvisor.service;

import com.example.FinAdvisor.dto.auth.AuthResponse;
import com.example.FinAdvisor.dto.auth.LoginRequest;
import com.example.FinAdvisor.dto.auth.RegisterRequest;
import com.example.FinAdvisor.entity.User;
import com.example.FinAdvisor.exception.EmailAlreadyExistsException;
import com.example.FinAdvisor.exception.InvalidCredentialsException;
import com.example.FinAdvisor.exception.UserNotFoundException;
import com.example.FinAdvisor.repository.UserRepository;
import com.example.FinAdvisor.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse register(RegisterRequest request) {

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new EmailAlreadyExistsException(
                    "Registration failed: Email already exists -> " + request.getEmail());
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getEmail());
        return new AuthResponse(token);
    }

    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "Login failed: User not found -> " + request.getEmail()));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException(
                    "Login failed: Invalid credentials for email -> " + request.getEmail());
        }

        String token = jwtUtil.generateToken(user.getEmail());
        return new AuthResponse(token);
    }
}

