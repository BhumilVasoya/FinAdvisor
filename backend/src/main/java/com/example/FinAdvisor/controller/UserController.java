package com.example.FinAdvisor.controller;

import com.example.FinAdvisor.dto.user.ChangePasswordRequest;
import com.example.FinAdvisor.dto.user.UpdateProfileRequest;
import com.example.FinAdvisor.entity.User;
import com.example.FinAdvisor.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication authentication) {

        String email = authentication.getName(); // from JWT
        User user = userService.getCurrentUser(email);

        return ResponseEntity.ok(Map.of(
                "id", user.getId(),
                "name", user.getName(),
                "email", user.getEmail()
        ));
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(
            Authentication authentication,
            @RequestBody UpdateProfileRequest request) {

        String email = authentication.getName();
        User updatedUser = userService.updateProfile(email, request);

        return ResponseEntity.ok(Map.of(
                "message", "Profile updated successfully",
                "name", updatedUser.getName()
        ));
    }

    @PutMapping("/password")
    public ResponseEntity<?> changePassword(
            Authentication authentication,
            @RequestBody ChangePasswordRequest request) {

        String email = authentication.getName();
        userService.changePassword(email, request);

        return ResponseEntity.ok("Password changed successfully");
    }
}

