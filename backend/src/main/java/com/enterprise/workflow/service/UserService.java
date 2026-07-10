package com.enterprise.workflow.service;

import com.enterprise.workflow.config.JwtService;
import com.enterprise.workflow.dto.AuthRequest;
import com.enterprise.workflow.dto.AuthResponse;
import com.enterprise.workflow.dto.RegisterRequest;
import com.enterprise.workflow.dto.UserRequest;
import com.enterprise.workflow.dto.UserResponse;
import com.enterprise.workflow.model.Role;
import com.enterprise.workflow.model.User;
import com.enterprise.workflow.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = new User(
                request.getFullName(),
                passwordEncoder.encode(request.getPassword()),
                request.getEmail(),
                Role.EMPLOYEE // Force CANDIDATE/EMPLOYEE role for all public registrations
        );
        user.setActive(true);
        user = userRepository.save(user);
        
        var springUser = new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole().name());
        String token = jwtService.generateToken(claims, springUser);
        return new AuthResponse(token, user.getEmail(), user.getFullName(), user.getRole().name());
    }

    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        
        var springUser = new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole().name());
        String token = jwtService.generateToken(claims, springUser);
        return new AuthResponse(token, user.getEmail(), user.getFullName(), user.getRole().name());
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public List<User> findReviewers() {
        return userRepository.findByRole(Role.REVIEWER);
    }

    public List<UserResponse> findAllUsers(User admin) {
        if (admin.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Only admins can fetch all users");
        }
        return userRepository.findAll().stream()
                .map(u -> new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getRole().name(), u.isActive()))
                .collect(java.util.stream.Collectors.toList());
    }

    public UserResponse createUser(UserRequest request, User admin) {
        if (admin.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Only admins can create users");
        }
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }
        User user = new User(
                request.getFullName(),
                passwordEncoder.encode(request.getPassword()),
                request.getEmail(),
                Role.valueOf(request.getRole())
        );
        user.setActive(request.isActive());
        user = userRepository.save(user);
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole().name(), user.isActive());
    }

    public UserResponse updateUser(Long id, UserRequest request, User admin) {
        if (admin.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Only admins can update users");
        }
        User user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setFullName(request.getFullName());
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        user.setRole(Role.valueOf(request.getRole()));
        user.setActive(request.isActive());
        user = userRepository.save(user);
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole().name(), user.isActive());
    }

    public void deactivateUser(Long id, User admin) {
        if (admin.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Only admins can deactivate users");
        }
        User user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setActive(false);
        userRepository.save(user);
    }
}
