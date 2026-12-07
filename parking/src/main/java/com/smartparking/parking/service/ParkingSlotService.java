
package com.smartparking.parking.service;

import com.smartparking.parking.model.Booking;
import com.smartparking.parking.model.ParkingSlot;
import com.smartparking.parking.model.User;

import com.smartparking.parking.repository.BookingRepository;
import com.smartparking.parking.repository.ParkingSlotRepository;
import com.smartparking.parking.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ParkingSlotService {

    private final ParkingSlotRepository slotRepo;
    private final BookingRepository bookingRepo;
    private final UserRepository userRepo;

    public ParkingSlotService(ParkingSlotRepository slotRepo,
                              BookingRepository bookingRepo,
                              UserRepository userRepo) {
        this.slotRepo = slotRepo;
        this.bookingRepo = bookingRepo;
        this.userRepo = userRepo;
    }

    // GET ALL SLOTS
    public List<ParkingSlot> getAllSlots() {
        return slotRepo.findAll();
    }

    // SAVE SLOT
    public void saveSlot(ParkingSlot slot) {
        slotRepo.save(slot);
    }

    // GET SLOT BY ID
    public ParkingSlot getSlotById(Long id) {
        return slotRepo.findById(id).orElse(null);
    }

    // DELETE SLOT
    public void deleteSlot(Long id) {
        slotRepo.deleteById(id);
    }

    // SAVE BOOKING
    public void saveBooking(Booking booking) {
        bookingRepo.save(booking);
    }

    // DELETE BOOKING
    public void deleteBooking(Long id) {
        bookingRepo.deleteById(id);
    }

    // GET BOOKING BY ID
    public Booking getBookingById(Long id) {
        return bookingRepo.findById(id).orElse(null);
    }

    // GET ALL BOOKINGS
    public List<Booking> getAllBookings() {
        return bookingRepo.findAll();
    }

    // USER BOOKINGS
    public List<Booking> getUserBookings(String username) {
        return bookingRepo.findByUsername(username);
    }

    // GET ACTIVE BOOKINGS FOR A PARTICULAR SLOT AND DATE
    public List<Booking> getActiveBookingsForSlotAndDate(
            String slotNumber, String date) {

        return bookingRepo.findBySlotNumberAndDateAndBookingStatus(
                slotNumber,
                date,
                "ACTIVE"
        );
    }

    // GET ALL REGISTERED USERS
    public List<User> getAllUsers() {
        return userRepo.findAll();
    }

    // GET USER BY USERNAME
    public User getUserByUsername(String username) {
        return userRepo.findByUsername(username);
    }

    // DELETE USER
    public void deleteUser(Long id) {
        userRepo.deleteById(id);
    }

    // SAVE USER
public void saveUser(User user) {
    userRepo.save(user);
}
}
