package com.smartparking.parking.config;

import com.smartparking.parking.model.User;
import com.smartparking.parking.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initUsers(UserRepository userRepository) {
        return args -> {

            if (userRepository.findByUsername("admin").isEmpty()) {

                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword("admin123");
                admin.setRole("ADMIN");

                userRepository.save(admin);
            }

            if (userRepository.findByUsername("navya").isEmpty()) {

                User user = new User();
                user.setUsername("navya");
                user.setPassword("password");
                user.setRole("USER");

                userRepository.save(user);
            }
        };
    }
}
