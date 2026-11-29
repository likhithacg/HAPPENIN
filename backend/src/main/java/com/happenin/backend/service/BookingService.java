
package com.happenin.backend.service;

import com.happenin.backend.entity.Event;
import com.happenin.backend.entity.User;
import com.happenin.backend.entity.UserRole;
import com.happenin.backend.entity.Ticket;
import com.happenin.backend.entity.TicketStatus;
import com.happenin.backend.entity.booking.Booking;
import com.happenin.backend.bookingdto.BookingRequest;
import com.happenin.backend.bookingdto.BookingResponse;
import com.happenin.backend.repository.BookingRepository;
import com.happenin.backend.repository.EventRepository;
import com.happenin.backend.repository.UserRepository;
import com.happenin.backend.repository.TicketRepository;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;

    public BookingService(
            BookingRepository bookingRepository,
            EventRepository eventRepository,
            UserRepository userRepository,
            TicketRepository ticketRepository,
            NotificationService notificationService,
            EmailService emailService) {

        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
        this.notificationService = notificationService;
        this.emailService = emailService;
    }

    // CREATE BOOKING FOR FREE EVENTS ONLY
    @Transactional
    public BookingResponse createBooking(BookingRequest request) {

        validateRequest(request);

        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Event not found."));

        if (event.getPrice().signum() > 0) {
            throw new IllegalArgumentException(
                    "Paid events must be booked through Razorpay.");
        }

        return createBookingInternal(request, event, false);
    }

    // CREATE PENDING BOOKING FOR RAZORPAY PAYMENT
    @Transactional
    public BookingResponse createPendingPaymentBooking(
            BookingRequest request) {

        validateRequest(request);

        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Event not found."));

        if (event.getPrice().signum() <= 0) {
            throw new IllegalArgumentException(
                    "Free events should use the normal booking process.");
        }

        return createBookingInternal(request, event, true);
    }

    // COMMON BOOKING CREATION LOGIC
    private BookingResponse createBookingInternal(
            BookingRequest request,
            Event event,
            boolean paymentRequired) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found."));

        if (user.getRole() != UserRole.ATTENDEE) {
            throw new IllegalArgumentException(
                    "Only attendees can book events.");
        }

        if (!event.isPublished()) {
            throw new IllegalArgumentException(
                    "This event is not available for booking.");
        }

        // PREVENT DUPLICATE ACTIVE BOOKINGS
        boolean alreadyConfirmed =
                bookingRepository.existsByUserIdAndEventIdAndBookingStatus(
                        user.getId(), event.getId(), "CONFIRMED");

        boolean paymentPending =
                bookingRepository.existsByUserIdAndEventIdAndBookingStatus(
                        user.getId(), event.getId(), "PENDING_PAYMENT");

        if (alreadyConfirmed || paymentPending) {
            throw new IllegalArgumentException(
                    "You already have an active booking for this event.");
        }

        // CHECK EVENT CAPACITY
        List<Booking> existingBookings =
                bookingRepository.findByEventId(event.getId());

        int bookedTickets = existingBookings.stream()
                .filter(booking ->
                        !"CANCELLED".equals(booking.getBookingStatus()))
                .mapToInt(Booking::getTicketCount)
                .sum();

        if (bookedTickets + request.getTicketCount()
                > event.getCapacity()) {

            throw new IllegalArgumentException(
                    "Not enough tickets available.");
        }

        Booking booking = new Booking();

        booking.setUser(user);
        booking.setEvent(event);
        booking.setTicketCount(request.getTicketCount());

        if (paymentRequired) {
            booking.setBookingStatus("PENDING_PAYMENT");
        } else {
            booking.setBookingStatus("CONFIRMED");
        }

        Booking savedBooking = bookingRepository.save(booking);

        if (!paymentRequired) {

            // GENERATE QR TICKETS
            generateTickets(savedBooking);

            // SEND NOTIFICATION
            notificationService.createNotification(
                    user.getId(),
                    event.getId(),
                    "Booking Confirmed! 🎉",
                    "Your booking for " + event.getTitle()
                            + " is confirmed. Your digital QR tickets are ready.",
                    "BOOKING_CONFIRMED"
            );

            // SEND BOOKING CONFIRMATION EMAIL
            try {
                emailService.sendBookingConfirmation(
                        user.getEmail(),
                        event.getTitle()
                );
            } catch (RuntimeException e) {
                System.err.println(
                        "Booking confirmation email failed: "
                                + e.getMessage());
            }
        }

        return convertToResponse(savedBooking);
    }

    // VALIDATE BOOKING REQUEST
    private void validateRequest(BookingRequest request) {

        if (request == null ||
                request.getUserId() == null ||
                request.getEventId() == null) {

            throw new IllegalArgumentException(
                    "Invalid booking request.");
        }

        if (request.getTicketCount() == null ||
                request.getTicketCount() <= 0) {

            throw new IllegalArgumentException(
                    "Ticket quantity must be greater than zero.");
        }

        // PREVENT EXCESSIVE TICKET BOOKINGS
        if (request.getTicketCount() > 10) {
            throw new IllegalArgumentException(
                    "You can book a maximum of 10 tickets at a time.");
        }
    }

    // SAVE RAZORPAY ORDER DETAILS
    @Transactional
    public void saveRazorpayOrder(
            Long bookingId,
            String razorpayOrderId,
            Long paymentAmount) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Booking not found."));

        if (!"PENDING_PAYMENT".equals(booking.getBookingStatus())) {
            throw new IllegalArgumentException(
                    "Booking is not awaiting payment.");
        }

        if (razorpayOrderId == null || razorpayOrderId.isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid Razorpay order ID.");
        }

        if (paymentAmount == null || paymentAmount <= 0) {
            throw new IllegalArgumentException(
                    "Invalid payment amount.");
        }

        booking.setRazorpayOrderId(razorpayOrderId);
        booking.setPaymentAmount(paymentAmount);

        bookingRepository.save(booking);
    }

    // CONFIRM BOOKING AFTER PAYMENT VERIFICATION
    @Transactional
    public BookingResponse confirmPaidBooking(
            Long bookingId,
            String razorpayOrderId,
            String razorpayPaymentId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Booking not found."));

        if (razorpayOrderId == null || razorpayPaymentId == null
                || razorpayOrderId.isBlank()
                || razorpayPaymentId.isBlank()) {

            throw new IllegalArgumentException(
                    "Invalid payment details.");
        }

        // CHECK IF BOOKING IS ALREADY CONFIRMED
        if ("CONFIRMED".equals(booking.getBookingStatus())) {

            if (razorpayPaymentId.equals(
                    booking.getRazorpayPaymentId())) {

                return convertToResponse(booking);
            }

            throw new IllegalArgumentException(
                    "Booking has already been paid.");
        }

        // CHECK BOOKING STATUS
        if (!"PENDING_PAYMENT".equals(booking.getBookingStatus())) {
            throw new IllegalArgumentException(
                    "Booking is not awaiting payment.");
        }

        // VERIFY RAZORPAY ORDER
        if (!razorpayOrderId.equals(booking.getRazorpayOrderId())) {
            throw new IllegalArgumentException(
                    "Invalid Razorpay order.");
        }

        // PREVENT PAYMENT REUSE
        if (bookingRepository.existsByRazorpayPaymentId(razorpayPaymentId)) {
            throw new IllegalArgumentException(
                    "This payment has already been used for another booking.");
        }

        // CONFIRM PAYMENT
        booking.setRazorpayPaymentId(razorpayPaymentId);
        booking.setBookingStatus("CONFIRMED");

        Booking savedBooking = bookingRepository.save(booking);

        // GENERATE DIGITAL QR TICKETS
        generateTickets(savedBooking);

        // SEND BOOKING CONFIRMATION NOTIFICATION
        notificationService.createNotification(
                booking.getUser().getId(),
                booking.getEvent().getId(),
                "Payment Successful! 🎉",
                "Your payment was successful and your booking for "
                        + booking.getEvent().getTitle()
                        + " is confirmed. Your digital QR tickets are ready.",
                "BOOKING_CONFIRMED"
        );

        // SEND PAYMENT CONFIRMATION EMAIL
        try {
            emailService.sendPaymentConfirmation(
                    booking.getUser().getEmail(),
                    booking.getEvent().getTitle()
            );
        } catch (RuntimeException e) {
            System.err.println(
                    "Payment confirmation email failed: "
                            + e.getMessage());
        }

        return convertToResponse(savedBooking);
    }

    // GENERATE DIGITAL QR TICKETS
    private void generateTickets(Booking booking) {

        for (int i = 0; i < booking.getTicketCount(); i++) {

            Ticket ticket = new Ticket();

            String ticketCode = "HAP-" +
                    UUID.randomUUID().toString()
                            .replace("-", "")
                            .substring(0, 16)
                            .toUpperCase();

            ticket.setTicketCode(ticketCode);
            ticket.setBooking(booking);
            ticket.setStatus(TicketStatus.VALID);
            ticket.setQrCode(generateQrCode(ticketCode));

            ticketRepository.save(ticket);
        }
    }

    // GENERATE QR CODE IMAGE
    private String generateQrCode(String ticketCode) {

        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();

            BitMatrix bitMatrix = qrCodeWriter.encode(
                    ticketCode,
                    BarcodeFormat.QR_CODE,
                    250,
                    250
            );

            ByteArrayOutputStream outputStream =
                    new ByteArrayOutputStream();

            MatrixToImageWriter.writeToStream(
                    bitMatrix,
                    "PNG",
                    outputStream
            );

            String base64Image = Base64.getEncoder()
                    .encodeToString(outputStream.toByteArray());

            return "data:image/png;base64," + base64Image;

        } catch (WriterException | IOException e) {

            throw new IllegalStateException(
                    "Unable to generate ticket QR code.", e);
        }
    }

    // GET USER BOOKINGS
    public List<BookingResponse> getUserBookings(Long userId) {

        return bookingRepository.findByUserId(userId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // CANCEL BOOKING
    @Transactional
    public BookingResponse cancelBooking(Long bookingId, Long userId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Booking not found."));

        if (!booking.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException(
                    "You are not authorized to cancel this booking.");
        }

        if ("CANCELLED".equals(booking.getBookingStatus())) {
            throw new IllegalArgumentException(
                    "This booking has already been cancelled.");
        }

        String previousStatus = booking.getBookingStatus();

        booking.setBookingStatus("CANCELLED");

        if ("CONFIRMED".equals(previousStatus)) {

            List<Ticket> tickets =
                    ticketRepository.findByBookingId(bookingId);

            for (Ticket ticket : tickets) {
                ticket.setStatus(TicketStatus.CANCELLED);
            }

            ticketRepository.saveAll(tickets);
        }

        Booking updatedBooking = bookingRepository.save(booking);

        // SEND BOOKING CANCELLATION NOTIFICATION
        notificationService.createNotification(
                booking.getUser().getId(),
                booking.getEvent().getId(),
                "Booking Cancelled",
                "Your booking for "
                        + booking.getEvent().getTitle()
                        + " has been cancelled. Your tickets are no longer valid.",
                "BOOKING_CANCELLED"
        );

        return convertToResponse(updatedBooking);
    }

    // CONVERT BOOKING ENTITY TO RESPONSE
    private BookingResponse convertToResponse(Booking booking) {

        return new BookingResponse(
                booking.getId(),
                booking.getEvent().getId(),
                booking.getEvent().getTitle(),
                booking.getUser().getFullName(),
                booking.getTicketCount(),
                booking.getBookingStatus(),
                booking.getBookingDate()
        );
    }
}
