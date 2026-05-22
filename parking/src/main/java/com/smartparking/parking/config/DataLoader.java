package com.smartparking.parking.config;

import com.smartparking.parking.model.User;
import com.smartparking.parking.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner initDatabase(UserRepository repository) {
        return args -> {

            if (repository.findByUsername("navya").isEmpty()) {

                User admin = new User();
                admin.setUsername("navya");
                admin.setPassword("password");
                admin.setRole("ADMIN");

                repository.save(admin);
            }
        };
    }
}