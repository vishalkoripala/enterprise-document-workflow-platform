package com.enterprise.workflow.config;

import com.enterprise.workflow.model.Role;
import com.enterprise.workflow.model.User;
import com.enterprise.workflow.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        List<User> admins = userRepository.findByRole(Role.ADMIN);
        
        if (admins.isEmpty()) {
            System.out.println("No HR Admin found. Creating default bootstrap admin account...");
            User admin = new User(
                    "System Admin",
                    passwordEncoder.encode("admin123"),
                    "admin@enterprise.com",
                    Role.ADMIN
            );
            admin.setActive(true);
            userRepository.save(admin);
            System.out.println("Bootstrap Admin Created!");
            System.out.println("Email: admin@enterprise.com");
            System.out.println("Password: admin123");
        }
    }
}
