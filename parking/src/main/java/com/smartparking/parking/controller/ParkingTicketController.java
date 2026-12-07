
package com.smartparking.parking.controller;

import com.smartparking.parking.model.Booking;
import com.smartparking.parking.service.ParkingSlotService;
import com.smartparking.parking.util.QRCodeGenerator;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Element;
import com.lowagie.text.pdf.PdfWriter;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.io.ByteArrayOutputStream;
import java.security.Principal;

@Controller
public class ParkingTicketController {

    private final ParkingSlotService service;

    public ParkingTicketController(ParkingSlotService service) {
        this.service = service;
    }

    // DOWNLOAD PARKING TICKET PDF
    @GetMapping("/user/ticket/{id}/download")
    public ResponseEntity<byte[]> downloadTicket(
            @PathVariable Long id,
            Principal principal) {

        try {

            // Get booking from database
            Booking booking = service.getBookingById(id);

            // Security validation
            if (booking == null || principal == null
                    || !booking.getUsername().equals(principal.getName())
                    || !"PAID".equals(booking.getPaymentStatus())
                    || !"ACTIVE".equals(booking.getBookingStatus())) {

                return ResponseEntity.notFound().build();
            }

            // Generate QR code with complete booking details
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

            byte[] qrBytes =
                    QRCodeGenerator.generateQRCode(qrData);

            // Create PDF
            ByteArrayOutputStream outputStream =
                    new ByteArrayOutputStream();

            Document document = new Document();

            PdfWriter.getInstance(document, outputStream);

            document.open();

            // Fonts
            Font titleFont = FontFactory.getFont(
                    FontFactory.HELVETICA_BOLD,
                    22
            );

            Font headingFont = FontFactory.getFont(
                    FontFactory.HELVETICA_BOLD,
                    16
            );

            Font normalFont = FontFactory.getFont(
                    FontFactory.HELVETICA,
                    12
            );

            Font boldFont = FontFactory.getFont(
                    FontFactory.HELVETICA_BOLD,
                    12
            );

            // Title
            Paragraph title = new Paragraph(
                    "SMART PARKING SYSTEM",
                    titleFont
            );

            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(10);

            document.add(title);

            // Subtitle
            Paragraph subtitle = new Paragraph(
                    "PARKING BOOKING TICKET",
                    headingFont
            );

            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(20);

            document.add(subtitle);

            // Booking ID
            document.add(new Paragraph(
                    "Booking ID: " + booking.getId(),
                    boldFont
            ));

            document.add(new Paragraph(" "));

            // Booking Details
            document.add(new Paragraph(
                    "Customer Name: " + booking.getUsername(),
                    normalFont
            ));

            document.add(new Paragraph(
                    "Vehicle Number: " + booking.getVehicleNumber(),
                    normalFont
            ));

            document.add(new Paragraph(
                    "Parking Slot: " + booking.getSlotNumber(),
                    normalFont
            ));

            document.add(new Paragraph(
                    "Booking Date: " + booking.getDate(),
                    normalFont
            ));

            document.add(new Paragraph(
                    "Entry Time: " + booking.getInTime(),
                    normalFont
            ));

            document.add(new Paragraph(
                    "Exit Time: " + booking.getOutTime(),
                    normalFont
            ));

            document.add(new Paragraph(
                    "Amount Paid: Rs. " + booking.getAmount(),
                    boldFont
            ));

            document.add(new Paragraph(
                    "Payment Status: " + booking.getPaymentStatus(),
                    boldFont
            ));

            document.add(new Paragraph(
                    "Booking Status: " + booking.getBookingStatus(),
                    boldFont
            ));

            document.add(new Paragraph(" "));
            document.add(new Paragraph(" "));

            // QR Code Image
            Image qrImage = Image.getInstance(qrBytes);

            qrImage.scaleToFit(180, 180);
            qrImage.setAlignment(Element.ALIGN_CENTER);

            document.add(qrImage);

            // QR Description
            Paragraph qrText = new Paragraph(
                    "Scan this QR code to view your complete booking details.",
                    normalFont
            );

            qrText.setAlignment(Element.ALIGN_CENTER);
            qrText.setSpacingBefore(10);

            document.add(qrText);

            document.add(new Paragraph(" "));
            document.add(new Paragraph(" "));

            // Footer
            Paragraph footer = new Paragraph(
                    "Thank you for using Smart Parking System!",
                    normalFont
            );

            footer.setAlignment(Element.ALIGN_CENTER);

            document.add(footer);

            document.close();

            // Return PDF for download
            byte[] pdfBytes = outputStream.toByteArray();

            return ResponseEntity.ok()
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=ParkingTicket_"
                                    + booking.getId() + ".pdf"
                    )
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity.internalServerError().build();
        }
    }
}
