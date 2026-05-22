package com.smartparking.parking.controller;

import com.smartparking.parking.model.Slot;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
public class ParkingController {

    private List<Slot> slots = new ArrayList<>();

    public ParkingController() {
        for (int i = 1; i <= 2000; i++) {
            slots.add(new Slot(i, "Available"));
        }
    }

    @GetMapping("/")
public String home(
        @RequestParam(required = false) Integer search,
        Model model) {

    List<Slot> filteredSlots = new ArrayList<>(slots);

    if (search != null) {
        filteredSlots.clear();
        for (Slot slot : slots) {
            if (slot.getId() == search) {
                filteredSlots.add(slot);
                break;
            }
        }
    }

    long availableCount = filteredSlots.stream()
            .filter(s -> s.getStatus().equals("Available"))
            .count();

    long occupiedCount = filteredSlots.size() - availableCount;

    model.addAttribute("slots", filteredSlots);
    model.addAttribute("availableCount", availableCount);
    model.addAttribute("occupiedCount", occupiedCount);
    model.addAttribute("search", search);

    return "index";
}
@GetMapping("/admin")
public String adminDashboard(Model model) {

    int totalSlots = slots.size();

    int availableCount = 0;
    for (Slot slot : slots) {
        if (slot.getStatus().equals("Available")) {
            availableCount++;
        }
    }

    int occupiedCount = totalSlots - availableCount;

    double occupancyPercentage =
            ((double) occupiedCount / totalSlots) * 100;

    model.addAttribute("totalSlots", totalSlots);
    model.addAttribute("availableCount", availableCount);
    model.addAttribute("occupiedCount", occupiedCount);
    model.addAttribute("occupancyPercentage", 
            String.format("%.2f", occupancyPercentage));

    return "admin";
}
@GetMapping("/login")
public String login() {
    return "login";
}




     @PostMapping("/toggle/{id}")
    public String toggleSlot(@PathVariable int id) {
        for (Slot slot : slots) {
            if (slot.getId() == id) {
                if (slot.getStatus().equals("Available")) {
                    slot.setStatus("Occupied");
                } else {
                    slot.setStatus("Available");
                }
                break;
            }
        }
        return "redirect:/";
    }
}
