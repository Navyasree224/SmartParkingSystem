package com.smartparking.parking.repository;

import com.smartparking.parking.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUsername(String username);

    // Find active bookings for a particular slot and date
    List<Booking> findBySlotNumberAndDateAndBookingStatus(
            String slotNumber,
            String date,
            String bookingStatus
    );
}