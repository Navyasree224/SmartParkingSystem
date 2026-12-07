package com.smartparking.parking.controller;

import com.smartparking.parking.model.User;
import com.smartparking.parking.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ForgotPasswordController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public ForgotPasswordController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // OPEN FORGOT PASSWORD PAGE
    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "forgot_password";
    }

    // FIND USER AND DISPLAY SECURITY QUESTION
    @PostMapping("/forgot-password")
    public String findUser(
            @RequestParam String username,
            Model model) {

        User user = userRepository.findByUsername(username.trim());

        if (user == null || user.getSecurityQuestion() == null) {
            model.addAttribute("error",
                    "User not found or security question unavailable.");
            return "forgot_password";
        }

        model.addAttribute("username", user.getUsername());
        model.addAttribute("securityQuestion",
                user.getSecurityQuestion());

        return "verify_security";
    }

    // VERIFY ANSWER
    @PostMapping("/verify-security")
    public String verifySecurity(
            @RequestParam String username,
            @RequestParam String securityAnswer,
            Model model) {

        User user = userRepository.findByUsername(username.trim());

        if (user == null || user.getSecurityAnswer() == null
                || !passwordEncoder.matches(
                        securityAnswer.trim().toLowerCase(),
                        user.getSecurityAnswer())) {

            model.addAttribute("error", "Incorrect security answer.");
            model.addAttribute("username", username);
            model.addAttribute("securityQuestion",
                    user == null ? "" : user.getSecurityQuestion());

            return "verify_security";
        }

        model.addAttribute("username", user.getUsername());

        return "reset_password";
    }

    // RESET PASSWORD
    @PostMapping("/reset-password")
    public String resetPassword(
            @RequestParam String username,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            RedirectAttributes redirectAttributes) {

        User user = userRepository.findByUsername(username.trim());

        if (user == null) {
            redirectAttributes.addFlashAttribute(
                    "error", "User not found.");
            return "redirect:/forgot-password";
        }

        if (newPassword.length() < 6) {
            redirectAttributes.addFlashAttribute(
                    "error", "Password must contain at least 6 characters.");
            return "redirect:/forgot-password";
        }

        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute(
                    "error", "Passwords do not match.");
            return "redirect:/forgot-password";
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        redirectAttributes.addFlashAttribute(
                "success", "Password changed successfully. Please login.");

        return "redirect:/login";
    }
}
