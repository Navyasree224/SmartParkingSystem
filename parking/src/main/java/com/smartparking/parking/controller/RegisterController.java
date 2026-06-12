package com.smartparking.parking.controller;

import com.smartparking.parking.model.User;
import com.smartparking.parking.repository.UserRepository;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class RegisterController {

    private final UserRepository userRepository;

    public RegisterController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // OPEN REGISTER PAGE
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    // SAVE USER
    @PostMapping("/register")
    public String registerUser(@RequestParam String username,
                               @RequestParam String password) {

        User user = new User();

        user.setUsername(username);
        user.setPassword(password);

        // DEFAULT ROLE
        user.setRole("ROLE_USER");

        userRepository.save(user);

        return "redirect:/login";
    }
}