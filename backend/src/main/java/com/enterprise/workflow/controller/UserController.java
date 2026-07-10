package com.enterprise.workflow.controller;

import com.enterprise.workflow.dto.UserRequest;
import com.enterprise.workflow.dto.UserResponse;
import com.enterprise.workflow.model.User;
import com.enterprise.workflow.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            User admin = userService.findByEmail(userDetails.getUsername());
            return ResponseEntity.ok(userService.findAllUsers(admin));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(403).build();
        }
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@RequestBody UserRequest request, @AuthenticationPrincipal UserDetails userDetails) {
        try {
            User admin = userService.findByEmail(userDetails.getUsername());
            return ResponseEntity.ok(userService.createUser(request, admin));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id, @RequestBody UserRequest request, @AuthenticationPrincipal UserDetails userDetails) {
        try {
            User admin = userService.findByEmail(userDetails.getUsername());
            return ResponseEntity.ok(userService.updateUser(id, request, admin));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateUser(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        try {
            User admin = userService.findByEmail(userDetails.getUsername());
            userService.deactivateUser(id, admin);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(403).build();
        }
    }
}
