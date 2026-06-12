package com.smartparking.parking.service;

import com.smartparking.parking.model.Booking;
import com.smartparking.parking.model.ParkingSlot;
import com.smartparking.parking.repository.BookingRepository;
import com.smartparking.parking.repository.ParkingSlotRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ParkingSlotService {

    private final ParkingSlotRepository slotRepo;
    private final BookingRepository bookingRepo;

    public ParkingSlotService(ParkingSlotRepository slotRepo,
                              BookingRepository bookingRepo) {
        this.slotRepo = slotRepo;
        this.bookingRepo = bookingRepo;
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
}