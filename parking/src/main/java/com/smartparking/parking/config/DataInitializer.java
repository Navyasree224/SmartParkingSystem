package com.smartparking.parking.config;

import com.smartparking.parking.model.User;
import com.smartparking.parking.repository.UserRepository;

import jakarta.annotation.PostConstruct;

import org.springframework.stereotype.Component;

@Component
public class DataInitializer {

    private final UserRepository userRepository;

    public DataInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostConstruct
    public void init() {

        // ADMIN
        if (userRepository.findByUsername("admin") == null) {

            User admin = new User();

            admin.setUsername("admin");
            admin.setPassword("admin123");
            admin.setRole("ROLE_ADMIN");

            userRepository.save(admin);
        }

        // USER
        if (userRepository.findByUsername("user") == null) {

            User user = new User();

            user.setUsername("user");
            user.setPassword("user123");
            user.setRole("ROLE_USER");

            userRepository.save(user);
        }
    }
}