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

    // DASHBOARD
    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        List<ParkingSlot> slots = service.getAllSlots();

        long totalSlots = slots.size();

        long availableSlots = slots.stream()
                .filter(ParkingSlot::isAvailable)
                .count();

        long occupiedSlots = totalSlots - availableSlots;

        double revenue = service.getAllBookings()
                .stream()
                .filter(b -> "PAID".equals(b.getPaymentStatus()))
                .mapToDouble(Booking::getAmount)
                .sum();

        model.addAttribute("slots", slots);
        model.addAttribute("totalSlots", totalSlots);
        model.addAttribute("availableSlots", availableSlots);
        model.addAttribute("occupiedSlots", occupiedSlots);
        model.addAttribute("revenue", revenue);

        return "admin_dashboard";
    }

    // OPEN ADD SLOT PAGE
    @GetMapping("/add")
    public String addSlotPage() {
        return "add_slot";
    }

    // SAVE SLOT
    @PostMapping("/save")
    public String saveSlot(@RequestParam String slotNumber,
                           @RequestParam String location) {

        ParkingSlot slot = new ParkingSlot();

        slot.setSlotNumber(slotNumber);
        slot.setLocation(location);
        slot.setAvailable(true);

        service.saveSlot(slot);

        return "redirect:/admin/dashboard";
    }

    // DELETE SLOT
    @GetMapping("/delete/{id}")
    public String deleteSlot(@PathVariable Long id) {

        service.deleteSlot(id);

        return "redirect:/admin/dashboard";
    }
}