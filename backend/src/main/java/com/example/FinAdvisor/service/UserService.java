package com.example.FinAdvisor.service;

import com.example.FinAdvisor.dto.user.ChangePasswordRequest;
import com.example.FinAdvisor.dto.user.UpdateProfileRequest;
import com.example.FinAdvisor.entity.User;
import com.example.FinAdvisor.exception.InvalidPasswordException;
import com.example.FinAdvisor.exception.UserNotFoundException;
import com.example.FinAdvisor.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class UserService {

    private static final Logger logger =
            LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User getCurrentUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    logger.error("User not found with email: {}", email);
                    return new UserNotFoundException(
                            "User not found with email: " + email);
                });
    }

    public User updateProfile(String email,
                              UpdateProfileRequest request) {

        User user = getCurrentUser(email);
        user.setName(request.getName());
        logger.info("User profile updated: {}", email);
        return userRepository.save(user);
    }

    public void changePassword(String email,
                               ChangePasswordRequest request) {

        User user = getCurrentUser(email);
        if (!passwordEncoder.matches(request.getOldPassword(),
                user.getPassword())) {
            logger.error("Invalid old password attempt for user: {}",
                    email);
            throw new InvalidPasswordException(
                    "Old password is incorrect");
        }
        user.setPassword(
                passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        logger.info("Password changed successfully for user: {}",
                email);
    }
}