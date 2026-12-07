package com.smartparking.parking.controller;

import com.smartparking.parking.model.Booking;
import com.smartparking.parking.model.ParkingSlot;
import com.smartparking.parking.model.User;
import com.smartparking.parking.service.ParkingSlotService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
        List<Booking> bookings = service.getAllBookings();

        long totalSlots = slots.size();

        long availableSlots = slots.stream()
                .filter(ParkingSlot::isAvailable)
                .count();

        long occupiedSlots = totalSlots - availableSlots;

        double revenue = bookings.stream()
                .filter(b -> "PAID".equals(b.getPaymentStatus()))
                .mapToDouble(Booking::getAmount)
                .sum();

        long totalBookings = bookings.size();

        long activeBookings = bookings.stream()
                .filter(b -> "ACTIVE".equals(b.getBookingStatus()))
                .count();

        long cancelledBookings = bookings.stream()
                .filter(b -> "CANCELLED".equals(b.getBookingStatus()))
                .count();

        LocalDate today = LocalDate.now();
        YearMonth currentMonth = YearMonth.now();

        long todayBookings = bookings.stream()
                .filter(b -> b.getBookingTime() != null)
                .filter(b -> b.getBookingTime().toLocalDate().equals(today))
                .count();

        long thisMonthBookings = bookings.stream()
                .filter(b -> b.getBookingTime() != null)
                .filter(b -> YearMonth.from(b.getBookingTime())
                        .equals(currentMonth))
                .count();

        // BOOKINGS FOR THE LAST 7 DAYS
        Map<String, Long> dailyStats = new LinkedHashMap<>();
        DateTimeFormatter dayFormatter =
                DateTimeFormatter.ofPattern("dd MMM");

        for (int i = 6; i >= 0; i--) {

            LocalDate date = today.minusDays(i);

            long count = bookings.stream()
                    .filter(b -> b.getBookingTime() != null)
                    .filter(b -> b.getBookingTime()
                            .toLocalDate().equals(date))
                    .count();

            dailyStats.put(date.format(dayFormatter), count);
        }

        // BOOKINGS FOR THE LAST 6 MONTHS
        Map<String, Long> monthlyStats = new LinkedHashMap<>();
        DateTimeFormatter monthFormatter =
                DateTimeFormatter.ofPattern("MMM yyyy");

        for (int i = 5; i >= 0; i--) {

            YearMonth month = currentMonth.minusMonths(i);

            long count = bookings.stream()
                    .filter(b -> b.getBookingTime() != null)
                    .filter(b -> YearMonth.from(b.getBookingTime())
                            .equals(month))
                    .count();

            monthlyStats.put(month.format(monthFormatter), count);
        }

        // CHART DATA
        List<String> dailyLabels =
                new ArrayList<>(dailyStats.keySet());

        List<Long> dailyValues =
                new ArrayList<>(dailyStats.values());

        List<String> monthlyLabels =
                new ArrayList<>(monthlyStats.keySet());

        List<Long> monthlyValues =
                new ArrayList<>(monthlyStats.values());

        // PARKING SLOT STATISTICS
        model.addAttribute("slots", slots);
        model.addAttribute("totalSlots", totalSlots);
        model.addAttribute("availableSlots", availableSlots);
        model.addAttribute("occupiedSlots", occupiedSlots);
        model.addAttribute("revenue", revenue);

        // BOOKING ANALYTICS
        model.addAttribute("totalBookings", totalBookings);
        model.addAttribute("activeBookings", activeBookings);
        model.addAttribute("cancelledBookings", cancelledBookings);
        model.addAttribute("todayBookings", todayBookings);
        model.addAttribute("thisMonthBookings", thisMonthBookings);

        // CHART LABELS AND VALUES
        model.addAttribute("dailyLabels", dailyLabels);
        model.addAttribute("dailyValues", dailyValues);
        model.addAttribute("monthlyLabels", monthlyLabels);
        model.addAttribute("monthlyValues", monthlyValues);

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

    // VIEW ALL BOOKINGS
    @GetMapping("/bookings")
    public String viewAllBookings(Model model) {

        List<Booking> bookings = service.getAllBookings();

        double totalRevenue = bookings.stream()
                .filter(b -> "PAID".equals(b.getPaymentStatus()))
                .mapToDouble(Booking::getAmount)
                .sum();

        long totalBookings = bookings.size();

        long activeBookings = bookings.stream()
                .filter(b -> "ACTIVE".equals(b.getBookingStatus()))
                .count();

        long cancelledBookings = bookings.stream()
                .filter(b -> "CANCELLED".equals(b.getBookingStatus()))
                .count();

        model.addAttribute("bookings", bookings);
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("totalBookings", totalBookings);
        model.addAttribute("activeBookings", activeBookings);
        model.addAttribute("cancelledBookings", cancelledBookings);

        return "admin_bookings";
    }

    // ADMIN CANCEL BOOKING
    @PostMapping("/cancel-booking/{id}")
    public String cancelBooking(@PathVariable Long id) {

        Booking booking = service.getBookingById(id);

        if (booking == null) {
            return "redirect:/admin/bookings";
        }

        if ("CANCELLED".equals(booking.getBookingStatus())) {
            return "redirect:/admin/bookings";
        }

        booking.setBookingStatus("CANCELLED");
        service.saveBooking(booking);

        List<Booking> activeBookings =
                service.getActiveBookingsForSlotAndDate(
                        booking.getSlotNumber(),
                        booking.getDate()
                );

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

        return "redirect:/admin/bookings";
    }

    // OPEN EDIT SLOT PAGE
    @GetMapping("/edit/{id}")
    public String editSlot(@PathVariable Long id, Model model) {

        ParkingSlot slot = service.getSlotById(id);

        if (slot == null) {
            return "redirect:/admin/dashboard";
        }

        model.addAttribute("slot", slot);

        return "edit_slot";
    }

    // UPDATE PARKING SLOT
    @PostMapping("/update")
    public String updateSlot(@RequestParam Long id,
                             @RequestParam String slotNumber,
                             @RequestParam String location) {

        ParkingSlot slot = service.getSlotById(id);

        if (slot == null) {
            return "redirect:/admin/dashboard";
        }

        slot.setSlotNumber(slotNumber);
        slot.setLocation(location);

        service.saveSlot(slot);

        return "redirect:/admin/dashboard";
    }

    // VIEW ALL REGISTERED USERS
    @GetMapping("/users")
    public String viewAllUsers(Model model) {

        List<User> users = service.getAllUsers();

        model.addAttribute("users", users);

        return "admin_users";
    }

    // VIEW INDIVIDUAL USER BOOKING HISTORY
    @GetMapping("/user-bookings/{username}")
    public String viewUserBookings(@PathVariable String username,
                                   Model model) {

        List<Booking> bookings = service.getUserBookings(username);

        model.addAttribute("username", username);
        model.addAttribute("bookings", bookings);

        return "admin_user_bookings";
    }

    // VIEW INDIVIDUAL USER DETAILS
    @GetMapping("/user-details/{username}")
    public String viewUserDetails(@PathVariable String username,
                                  Model model) {

        User user = service.getUserByUsername(username);

        if (user == null) {
            return "redirect:/admin/users";
        }

        model.addAttribute("user", user);

        return "admin_user_details";
    }

    // DELETE NORMAL USER ACCOUNT
    @PostMapping("/delete-user/{id}")
    public String deleteUser(@PathVariable Long id,
                             RedirectAttributes redirectAttributes) {

        User user = service.getAllUsers()
                .stream()
                .filter(u -> u.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (user == null) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "User not found.");

            return "redirect:/admin/users";
        }

        // PROTECT ADMIN ACCOUNTS
        String role = user.getRole().toUpperCase();

        if (role.equals("ADMIN") || role.equals("ROLE_ADMIN")) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Admin accounts cannot be deleted.");

            return "redirect:/admin/users";
        }

        // PROTECT USERS WHO HAVE BOOKING HISTORY
        if (!service.getUserBookings(user.getUsername()).isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "This user has booking records and cannot be deleted.");

            return "redirect:/admin/users";
        }

        service.deleteUser(id);

        redirectAttributes.addFlashAttribute(
                "successMessage", "User deleted successfully.");

        return "redirect:/admin/users";
    }

    // BULK ADD PARKING SLOTS
    @PostMapping("/bulk-save")
    public String bulkSaveSlots(
            @RequestParam String startingLetter,
            @RequestParam int numberOfSlots,
            @RequestParam String location,
            RedirectAttributes redirectAttributes) {

        startingLetter = startingLetter.trim().toUpperCase();

        // VALIDATE INPUTS
        if (!startingLetter.matches("[A-Z]")
                || numberOfSlots < 1
                || numberOfSlots > 1000
                || location == null
                || location.trim().isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Enter valid details. You can add 1 to 1000 slots.");

            return "redirect:/admin/add";
        }

        Set<String> existingSlotNumbers = new HashSet<>();

        for (ParkingSlot existing : service.getAllSlots()) {
            existingSlotNumbers.add(
                    existing.getSlotNumber().toUpperCase());
        }

        int added = 0;
        int skipped = 0;

        for (int i = 1; i <= numberOfSlots; i++) {

            String slotNumber = startingLetter + i;

            if (existingSlotNumbers.contains(slotNumber)) {
                skipped++;
                continue;
            }

            ParkingSlot slot = new ParkingSlot();

            slot.setSlotNumber(slotNumber);
            slot.setLocation(location.trim());
            slot.setAvailable(true);

            service.saveSlot(slot);

            existingSlotNumbers.add(slotNumber);
            added++;
        }

        redirectAttributes.addFlashAttribute(
                "successMessage",
                added + " slots added successfully. "
                        + skipped + " duplicates skipped.");

        return "redirect:/admin/dashboard";
    }
}