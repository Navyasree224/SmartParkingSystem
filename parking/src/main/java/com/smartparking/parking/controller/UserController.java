package com.smartparking.parking.controller;

import com.smartparking.parking.model.Booking;
import com.smartparking.parking.model.ParkingSlot;
import com.smartparking.parking.service.ParkingSlotService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Controller
@RequestMapping("/user")
public class UserController {

    private final ParkingSlotService service;

    public UserController(ParkingSlotService service) {
        this.service = service;
    }

    // ✅ VIEW SLOTS
    @GetMapping("/slots")
    public String viewSlots(Model model) {
        model.addAttribute("slots", service.getAllSlots());
        return "user_slots";
    }

    // ✅ OPEN BOOK FORM
    @GetMapping("/book/{id}")
    public String showBookingForm(@PathVariable Long id, Model model) {

        ParkingSlot slot = service.getSlotById(id);

        if (slot == null) {
            return "redirect:/user/slots";
        }

        model.addAttribute("slot", slot);
        return "book_slot";
    }

    // ✅ PROCESS BOOKING → REDIRECT TO PAYMENT
    @PostMapping("/book")
    public String processBooking(@RequestParam Long id,
                                @RequestParam String vehicleNumber,
                                @RequestParam String date,
                                @RequestParam String inTime,
                                @RequestParam String outTime,
                                Principal principal) {

        ParkingSlot slot = service.getSlotById(id);

        if (slot == null) {
            return "redirect:/user/slots";
        }

        long hours;
        try {
            LocalTime start = LocalTime.parse(inTime);
            LocalTime end = LocalTime.parse(outTime);

            hours = Duration.between(start, end).toHours();
            if (hours <= 0) hours = 1;

        } catch (Exception e) {
            return "redirect:/user/slots"; // avoid crash
        }

        double amount = hours * 20;

        Booking booking = new Booking();
        booking.setSlotNumber(slot.getSlotNumber());
        booking.setVehicleNumber(vehicleNumber);

        // ✅ SAFE USERNAME
        if (principal != null) {
            booking.setUsername(principal.getName());
        } else {
            booking.setUsername("guest");
        }

        booking.setDate(date);
        booking.setInTime(inTime);
        booking.setOutTime(outTime);
        booking.setAmount(amount);
        booking.setPaymentStatus("PENDING");
        booking.setBookingTime(LocalDateTime.now());

        service.saveBooking(booking);

        // update slot
        slot.setAvailable(false);
        slot.setVehicleNumber(vehicleNumber);
        service.saveSlot(slot);

        return "redirect:/user/payment/" + booking.getId();
    }

    // ✅ PAYMENT PAGE
    @GetMapping("/payment/{id}")
    public String paymentPage(@PathVariable Long id, Model model) {

        Booking booking = service.getBookingById(id);

        if (booking == null) {
            return "redirect:/user/slots";
        }

        model.addAttribute("booking", booking);
        return "payment";
    }

    // ✅ PROCESS PAYMENT
    @PostMapping("/pay")
    public String processPayment(@RequestParam Long bookingId) {

        Booking booking = service.getBookingById(bookingId);

        if (booking == null) {
            return "redirect:/user/slots";
        }

        booking.setPaymentStatus("PAID");
        service.saveBooking(booking);

        return "redirect:/user/payment-success";
    }

    // ✅ SUCCESS PAGE
    @GetMapping("/payment-success")
    public String success() {
        return "payment_success";
    }

    // ✅ CANCEL SLOT
    @GetMapping("/cancel/{id}")
    public String cancelBooking(@PathVariable Long id) {

        ParkingSlot slot = service.getSlotById(id);

        if (slot != null) {
            slot.setAvailable(true);
            slot.setVehicleNumber(null);
            service.saveSlot(slot);
        }

        return "redirect:/user/slots";
    }

    // ✅ HISTORY
    @GetMapping("/history")
    public String history(Model model, Principal principal) {

        if (principal != null) {
            model.addAttribute("bookings",
                    service.getUserBookings(principal.getName()));
        } else {
            model.addAttribute("bookings", java.util.Collections.emptyList());
        }

        return "user_history";
    }
}