package com.smartparking.parking.controller;

import com.smartparking.parking.model.Booking;
import com.smartparking.parking.model.ParkingSlot;
import com.smartparking.parking.service.ParkingSlotService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ParkingSlotService service;

    public AdminController(ParkingSlotService service) {
        this.service = service;
    }

    // ✅ Admin Dashboard
    @GetMapping("/dashboard")
    public String dashboard(Model model) {

    List<ParkingSlot> slots = service.getAllSlots();

    long total = slots.size();
    long available = slots.stream().filter(ParkingSlot::isAvailable).count();
    long occupied = total - available;

    double revenue = service.getTotalRevenue();

    model.addAttribute("totalSlots", total);
    model.addAttribute("availableSlots", available);
    model.addAttribute("occupiedSlots", occupied);
    model.addAttribute("totalRevenue", revenue);

    return "admin_dashboard";
    }

    // ✅ View all slots
    @GetMapping("/slots")
    public String viewSlots(Model model) {
        List<ParkingSlot> slots = service.getAllSlots();
        model.addAttribute("slots", slots);
        return "admin_slots";
    }

    // ✅ Show Add Slot Page (ONLY ONE METHOD)
    @GetMapping("/add-slot")
    public String addSlotPage(Model model) {
        model.addAttribute("slot", new ParkingSlot());
        return "add_slot";
    }

    // ✅ Save Slot
    @PostMapping("/add")
    public String addSlot(@ModelAttribute ParkingSlot slot) {
        service.saveSlot(slot);
        return "redirect:/admin/slots";
    }

    // ✅ Delete Slot
    @GetMapping("/delete/{id}")
    public String deleteSlot(@PathVariable Long id) {
        service.deleteSlot(id);
        return "redirect:/admin/slots";
    }
    @GetMapping("/bookings")
    public String allBookings(Model model) {

    model.addAttribute("bookings", service.getAllBookings());

    return "admin_bookings";
    }
}