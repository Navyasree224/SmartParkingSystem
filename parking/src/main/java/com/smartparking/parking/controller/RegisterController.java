
package com.smartparking.parking.controller;

import com.smartparking.parking.model.User;
import com.smartparking.parking.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class RegisterController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegisterController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // OPEN REGISTER PAGE
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    // REGISTER NEW USER
    @PostMapping("/register")
    public String registerUser(
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String securityQuestion,
            @RequestParam String securityAnswer) {

        // Clean input
        String cleanUsername = username.trim();
        String cleanEmail = email.trim().toLowerCase();
        String cleanAnswer = securityAnswer.trim().toLowerCase();

        // Validation
        if (cleanUsername.isEmpty()
                || cleanEmail.isEmpty()
                || password.length() < 6
                || securityQuestion.trim().isEmpty()
                || cleanAnswer.isEmpty()) {

            return "redirect:/register?error";
        }

        // Check duplicate username
        if (userRepository.findByUsername(cleanUsername) != null) {
            return "redirect:/register?exists";
        }

        // Create user
        User user = new User();

        user.setUsername(cleanUsername);
        user.setEmail(cleanEmail);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("ROLE_USER");

        // Security question and encrypted answer
        user.setSecurityQuestion(securityQuestion);
        user.setSecurityAnswer(passwordEncoder.encode(cleanAnswer));

        // Registration debug
        System.out.println("========== REGISTRATION DEBUG ==========");
        System.out.println("Username: " + user.getUsername());
        System.out.println("BCrypt hash generated: "
                + user.getPassword().startsWith("$2"));
        System.out.println("Password matches generated hash: "
                + passwordEncoder.matches(password, user.getPassword()));
        System.out.println("=======================================");

        // Save user to database
        userRepository.save(user);

        System.out.println("User registered successfully: "
                + cleanUsername);

        // Redirect to login
        return "redirect:/login?registered";
    }
}
