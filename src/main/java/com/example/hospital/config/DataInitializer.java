package com.example.hospital.config;

import com.example.hospital.entity.User;
import com.example.hospital.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        resetOrCreate("admin", "password", User.Role.ADMIN);
        resetOrCreate("doctor1", "password", User.Role.DOCTOR);
        resetOrCreate("receptionist1", "password", User.Role.RECEPTIONIST);
    }

    private void resetOrCreate(String username, String rawPassword, User.Role role) {
        User user = userRepository.findByUsername(username).orElse(new User());
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setEnabled(true);
        userRepository.save(user);
        System.out.println("✅ User ready: " + username + " / " + rawPassword);
    }
}