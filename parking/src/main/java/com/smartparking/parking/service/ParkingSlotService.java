package com.smartparking.parking.service;

import com.smartparking.parking.model.Booking;
import com.smartparking.parking.model.ParkingSlot;
import com.smartparking.parking.repository.BookingRepository;
import com.smartparking.parking.repository.ParkingSlotRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ParkingSlotService {

    private final ParkingSlotRepository repository;
    private final BookingRepository bookingRepository;

    // ✅ Constructor Injection (ONLY THIS)
    public ParkingSlotService(ParkingSlotRepository repository,
                              BookingRepository bookingRepository) {
        this.repository = repository;
        this.bookingRepository = bookingRepository;
    }

    // 🚗 SLOT METHODS

    public List<ParkingSlot> getAllSlots() {
        return repository.findAll();
    }

    public void saveSlot(ParkingSlot slot) {
        repository.save(slot);
    }

    public void deleteSlot(Long id) {
        repository.deleteById(id);
    }

    public ParkingSlot getSlotById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public void bookSlot(Long id) {
        ParkingSlot slot = repository.findById(id).orElseThrow();
        slot.setAvailable(false);
        repository.save(slot);
    }

    // 📊 BOOKING METHODS
    public Booking saveBooking(Booking booking) {
        return bookingRepository.save(booking);
    }

    public List<Booking> getUserBookings(String username) {
        return bookingRepository.findByUsername(username);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id).orElse(null);
    }

    public double getTotalRevenue() {
        return bookingRepository.findAll()
                .stream()
                .mapToDouble(Booking::getAmount)
                .sum();
    }
}