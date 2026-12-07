package com.smartparking.parking.controller;

import com.smartparking.parking.model.Booking;
import com.smartparking.parking.model.ParkingSlot;
import com.smartparking.parking.model.User;
import com.smartparking.parking.service.ParkingSlotService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Controller
@RequestMapping("/user")
public class UserController {

    private final ParkingSlotService service;
    private final PasswordEncoder passwordEncoder;

    public UserController(
            ParkingSlotService service,
            PasswordEncoder passwordEncoder) {

        this.service = service;
        this.passwordEncoder = passwordEncoder;
    }

    // VIEW USER PROFILE
    @GetMapping("/profile")
    public String viewProfile(Model model, Principal principal) {

        if (principal == null) {
            return "redirect:/login";
        }

        User user = service.getUserByUsername(principal.getName());

        if (user == null) {
            return "redirect:/user/slots";
        }

        model.addAttribute("user", user);

        return "user_profile";
    }

    // OPEN EDIT PROFILE PAGE
    @GetMapping("/edit-profile")
    public String editProfile(Model model, Principal principal) {

        if (principal == null) {
            return "redirect:/login";
        }

        User user = service.getUserByUsername(principal.getName());

        if (user == null) {
            return "redirect:/user/profile";
        }

        model.addAttribute("user", user);

        return "edit_profile";
    }

    // UPDATE USER PROFILE
    @PostMapping("/update-profile")
    public String updateProfile(
            @RequestParam String username,
            Principal principal,
            RedirectAttributes redirectAttributes,
            HttpServletRequest request,
            HttpServletResponse response) {

        if (principal == null) {
            return "redirect:/login";
        }

        User user = service.getUserByUsername(principal.getName());

        if (user == null) {
            return "redirect:/login";
        }

        String newUsername = username.trim();

        if (newUsername.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Username cannot be empty.");

            return "redirect:/user/edit-profile";
        }

        if (!newUsername.matches("^[a-zA-Z0-9_]{3,30}$")) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Username must be 3-30 characters and contain only letters, numbers, and underscores.");

            return "redirect:/user/edit-profile";
        }

        if (newUsername.equals(user.getUsername())) {
            redirectAttributes.addFlashAttribute(
                    "successMessage", "No changes were made.");

            return "redirect:/user/profile";
        }

        boolean usernameExists = service.getAllUsers()
                .stream()
                .anyMatch(existing ->
                        newUsername.equalsIgnoreCase(existing.getUsername())
                                && !existing.getId().equals(user.getId()));

        if (usernameExists) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "This username is already taken.");

            return "redirect:/user/edit-profile";
        }

        // Preserve booking history
        if (!service.getUserBookings(user.getUsername()).isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Username cannot be changed because you have booking history.");

            return "redirect:/user/edit-profile";
        }

        user.setUsername(newUsername);
        service.saveUser(user);

        // Log out after username change
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        new SecurityContextLogoutHandler()
                .logout(request, response, authentication);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Username updated successfully. Please log in with your new username.");

        return "redirect:/login";
    }

    // VIEW PARKING SLOTS
    @GetMapping("/slots")
    public String viewSlots(Model model, Principal principal) {

        if (principal == null) {
            return "redirect:/login";
        }

        List<ParkingSlot> slots = service.getAllSlots();

        long totalSlots = slots.size();

        long availableSlots = slots.stream()
                .filter(ParkingSlot::isAvailable)
                .count();

        long occupiedSlots = totalSlots - availableSlots;

        model.addAttribute("slots", slots);
        model.addAttribute("totalSlots", totalSlots);
        model.addAttribute("availableSlots", availableSlots);
        model.addAttribute("occupiedSlots", occupiedSlots);

        model.addAttribute("userBookings",
                service.getUserBookings(principal.getName())
                        .stream()
                        .filter(b -> "ACTIVE".equals(b.getBookingStatus()))
                        .toList());

        return "user_slots";
    }

    // OPEN BOOKING FORM
    @GetMapping("/book/{id}")
    public String showBookingForm(
            @PathVariable Long id,
            Model model) {

        ParkingSlot slot = service.getSlotById(id);

        if (slot == null) {
            return "redirect:/user/slots";
        }

        model.addAttribute("slot", slot);

        return "book_slot";
    }

    // PROCESS BOOKING
    @PostMapping("/book")
    public String processBooking(
            @RequestParam Long id,
            @RequestParam String vehicleNumber,
            @RequestParam String date,
            @RequestParam String inTime,
            @RequestParam String outTime,
            Principal principal) {

        ParkingSlot slot = service.getSlotById(id);

        if (slot == null || principal == null) {
            return "redirect:/user/slots";
        }

        try {
            LocalTime start = LocalTime.parse(inTime);
            LocalTime end = LocalTime.parse(outTime);

            if (!end.isAfter(start)) {
                return "redirect:/user/slots";
            }

            List<Booking> existingBookings =
                    service.getActiveBookingsForSlotAndDate(
                            slot.getSlotNumber(), date);

            for (Booking existing : existingBookings) {

                LocalTime existingStart =
                        LocalTime.parse(existing.getInTime());

                LocalTime existingEnd =
                        LocalTime.parse(existing.getOutTime());

                boolean overlap = start.isBefore(existingEnd)
                        && end.isAfter(existingStart);

                if (overlap) {
                    return "redirect:/user/slots";
                }
            }

            long hours = Duration.between(start, end).toHours();

            if (Duration.between(start, end).toMinutes() % 60 != 0) {
                hours++;
            }

            if (hours <= 0) {
                hours = 1;
            }

            double amount = hours * 20;

            Booking booking = new Booking();

            booking.setSlotNumber(slot.getSlotNumber());
            booking.setVehicleNumber(vehicleNumber);
            booking.setUsername(principal.getName());
            booking.setDate(date);
            booking.setInTime(inTime);
            booking.setOutTime(outTime);
            booking.setAmount(amount);
            booking.setPaymentStatus("PENDING");
            booking.setBookingStatus("ACTIVE");
            booking.setBookingTime(LocalDateTime.now());

            service.saveBooking(booking);

            slot.setAvailable(false);
            slot.setVehicleNumber(vehicleNumber);
            service.saveSlot(slot);

            return "redirect:/user/payment/" + booking.getId();

        } catch (Exception e) {
            return "redirect:/user/slots";
        }
    }

    // PAYMENT PAGE
    @GetMapping("/payment/{id}")
    public String paymentPage(
            @PathVariable Long id,
            Model model,
            Principal principal) {

        Booking booking = service.getBookingById(id);

        if (booking == null || principal == null
                || !booking.getUsername().equals(principal.getName())) {

            return "redirect:/user/slots";
        }

        model.addAttribute("booking", booking);

        return "payment";
    }

    // PROCESS PAYMENT
    @PostMapping("/pay")
    public String processPayment(
            @RequestParam Long bookingId,
            Principal principal) {

        Booking booking = service.getBookingById(bookingId);

        if (booking == null || principal == null
                || !booking.getUsername().equals(principal.getName())
                || !"ACTIVE".equals(booking.getBookingStatus())) {

            return "redirect:/user/slots";
        }

        booking.setPaymentStatus("PAID");
        service.saveBooking(booking);

        // Redirect with booking ID
        return "redirect:/user/payment-success/" + booking.getId();
    }

    // PAYMENT SUCCESS PAGE
    @GetMapping("/payment-success/{id}")
    public String success(
            @PathVariable Long id,
            Model model,
            Principal principal) {

        Booking booking = service.getBookingById(id);

        if (booking == null || principal == null
                || !booking.getUsername().equals(principal.getName())
                || !"PAID".equals(booking.getPaymentStatus())) {

            return "redirect:/user/slots";
        }

        // Send booking details to Thymeleaf
        model.addAttribute("booking", booking);

        return "payment_success";
    }

    // CANCEL BOOKING
    @PostMapping("/cancel/{id}")
    public String cancelBooking(
            @PathVariable Long id,
            Principal principal) {

        Booking booking = service.getBookingById(id);

        if (booking == null || principal == null) {
            return "redirect:/user/history";
        }

        if (!booking.getUsername().equals(principal.getName())) {
            return "redirect:/user/history";
        }

        if ("CANCELLED".equals(booking.getBookingStatus())) {
            return "redirect:/user/history";
        }

        booking.setBookingStatus("CANCELLED");
        service.saveBooking(booking);

        List<Booking> activeBookings =
                service.getActiveBookingsForSlotAndDate(
                        booking.getSlotNumber(),
                        booking.getDate());

        if (activeBookings.isEmpty()) {

            ParkingSlot slot = service.getAllSlots()
                    .stream()
                    .filter(s -> s.getSlotNumber()
                            .equals(booking.getSlotNumber()))
                    .findFirst()
                    .orElse(null);

            if (slot != null) {
                slot.setAvailable(true);
                slot.setVehicleNumber(null);
                service.saveSlot(slot);
            }
        }

        return "redirect:/user/history";
    }

    // BOOKING HISTORY
    @GetMapping("/history")
    public String history(
            Model model,
            Principal principal) {

        if (principal == null) {
            return "redirect:/login";
        }

        model.addAttribute("bookings",
                service.getUserBookings(principal.getName()));

        return "user_history";
    }

    // OPEN CHANGE PASSWORD PAGE
    @GetMapping("/change-password")
    public String changePasswordPage(Principal principal) {

        if (principal == null) {
            return "redirect:/login";
        }

        return "change_password";
    }

    // CHANGE PASSWORD
    @PostMapping("/change-password")
    public String changePassword(
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        if (principal == null) {
            return "redirect:/login";
        }

        User user = service.getUserByUsername(principal.getName());

        if (user == null) {
            return "redirect:/login";
        }

        // Check current password
        if (!passwordEncoder.matches(
                currentPassword, user.getPassword())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Current password is incorrect.");

            return "redirect:/user/change-password";
        }

        // Check new password length
        if (newPassword.length() < 6) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "New password must contain at least 6 characters.");

            return "redirect:/user/change-password";
        }

        // Check confirmation
        if (!newPassword.equals(confirmPassword)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "New passwords do not match.");

            return "redirect:/user/change-password";
        }

        // Prevent using the same password
        if (passwordEncoder.matches(
                newPassword, user.getPassword())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "New password must be different from the current password.");

            return "redirect:/user/change-password";
        }

        // Encode and save new password
        user.setPassword(passwordEncoder.encode(newPassword));
        service.saveUser(user);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Password changed successfully.");

        return "redirect:/user/profile";
    }
}