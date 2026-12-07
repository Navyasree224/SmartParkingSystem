package com.smartparking.parking.controller;

import com.smartparking.parking.model.Booking;
import com.smartparking.parking.service.ParkingSlotService;
import com.smartparking.parking.util.QRCodeGenerator;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
public class QRCodeController {

    private final ParkingSlotService service;

    public QRCodeController(ParkingSlotService service) {
        this.service = service;
    }

    // GENERATE BOOKING QR CODE
    @GetMapping("/user/booking-qr/{bookingId}")
    public ResponseEntity<byte[]> generateBookingQR(
            @PathVariable Long bookingId,
            Principal principal) {

        try {

            // Fetch booking
            Booking booking = service.getBookingById(bookingId);

            // Validate booking and logged-in user
            if (booking == null || principal == null
                    || !booking.getUsername().equals(principal.getName())) {

                return ResponseEntity.notFound().build();
            }

            // QR code content
            String qrData =
                    "SMART PARKING SYSTEM\n\n" +
                    "Booking ID: " + booking.getId() + "\n" +
                    "Customer: " + booking.getUsername() + "\n" +
                    "Vehicle Number: " + booking.getVehicleNumber() + "\n" +
                    "Parking Slot: " + booking.getSlotNumber() + "\n" +
                    "Booking Date: " + booking.getDate() + "\n" +
                    "Entry Time: " + booking.getInTime() + "\n" +
                    "Exit Time: " + booking.getOutTime() + "\n" +
                    "Amount Paid: Rs. " + booking.getAmount() + "\n" +
                    "Payment Status: " + booking.getPaymentStatus() + "\n" +
                    "Booking Status: " + booking.getBookingStatus();

            // Generate QR image
            byte[] qrImage =
                    QRCodeGenerator.generateQRCode(qrData);

            // Return QR image
            return ResponseEntity.ok()
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=booking-qr.png"
                    )
                    .contentType(MediaType.IMAGE_PNG)
                    .body(qrImage);

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity.internalServerError().build();
        }
    }
}