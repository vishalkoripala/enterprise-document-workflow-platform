package com.enterprise.workflow.controller;

import com.enterprise.workflow.dto.AuthRequest;
import com.enterprise.workflow.dto.AuthResponse;
import com.enterprise.workflow.dto.RegisterRequest;
import com.enterprise.workflow.model.User;
import com.enterprise.workflow.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        try {
            return ResponseEntity.ok(userService.register(request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        try {
            return ResponseEntity.ok(userService.login(request));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(null);
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        try {
            User user = userService.findByEmail(userDetails.getUsername());
            Map<String, Object> resp = new HashMap<>();
            resp.put("fullName", user.getFullName());
            resp.put("email", user.getEmail());
            resp.put("role", user.getRole().name());
            resp.put("id", user.getId());
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
    }

    @GetMapping("/reviewers")
    public ResponseEntity<?> getReviewers() {
        return ResponseEntity.ok(userService.findReviewers().stream()
                .map(u -> Map.of("id", u.getId(), "fullName", u.getFullName(), "email", u.getEmail()))
                .collect(Collectors.toList()));
    }
}
