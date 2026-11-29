
package com.happenin.backend.service;

import com.happenin.backend.bookingdto.BookingRequest;
import com.happenin.backend.bookingdto.BookingResponse;
import com.happenin.backend.entity.Event;
import com.happenin.backend.entity.booking.Booking;
import com.happenin.backend.paymentdto.PaymentRequest;
import com.happenin.backend.paymentdto.PaymentResponse;
import com.happenin.backend.paymentdto.PaymentVerificationRequest;
import com.happenin.backend.repository.BookingRepository;
import com.happenin.backend.repository.EventRepository;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class PaymentService {

    private final BookingService bookingService;
    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    public PaymentService(
            BookingService bookingService,
            BookingRepository bookingRepository,
            EventRepository eventRepository) {

        this.bookingService = bookingService;
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
    }

    // CREATE RAZORPAY ORDER
    @Transactional
    public PaymentResponse createOrder(PaymentRequest request)
            throws Exception {

        if (request == null ||
                request.getUserId() == null ||
                request.getEventId() == null ||
                request.getTicketCount() == null ||
                request.getTicketCount() <= 0) {

            throw new IllegalArgumentException(
                    "Invalid payment request.");
        }
        if (request.getTicketCount() > 10) {
    throw new IllegalArgumentException(
            "You can purchase a maximum of 10 tickets at a time.");
}

        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Event not found."));

        if (!event.isPublished()) {
            throw new IllegalArgumentException(
                    "Event is not available.");
        }

        if (event.getPrice().signum() <= 0) {
            throw new IllegalArgumentException(
                    "Use normal booking for free events.");
        }

        BigDecimal total = event.getPrice()
                .multiply(BigDecimal.valueOf(request.getTicketCount()));

        long amountInPaise = total
                .multiply(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();

        if (amountInPaise <= 0) {
            throw new IllegalArgumentException(
                    "Invalid payment amount.");
        }

        BookingRequest bookingRequest = new BookingRequest();
        bookingRequest.setUserId(request.getUserId());
        bookingRequest.setEventId(request.getEventId());
        bookingRequest.setTicketCount(request.getTicketCount());

        // IMPORTANT: Paid bookings must use this method.
        BookingResponse booking =
                bookingService.createPendingPaymentBooking(
                        bookingRequest);

        if (!"PENDING_PAYMENT".equals(booking.getBookingStatus())) {
            throw new IllegalArgumentException(
                    "Unable to create paid booking.");
        }

        RazorpayClient razorpayClient =
                new RazorpayClient(keyId, keySecret);

        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amountInPaise);
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", "HAP-" + booking.getBookingId());

        Order order = razorpayClient.orders.create(orderRequest);

        String orderId = order.get("id");

        bookingService.saveRazorpayOrder(
                booking.getBookingId(),
                orderId,
                amountInPaise
        );

        return new PaymentResponse(
                booking.getBookingId(),
                orderId,
                keyId,
                amountInPaise,
                "INR"
        );
    }

    // VERIFY RAZORPAY PAYMENT
    @Transactional
    public BookingResponse verifyPayment(
            PaymentVerificationRequest request) throws Exception {

        if (request == null ||
                request.getBookingId() == null ||
                request.getRazorpayOrderId() == null ||
                request.getRazorpayOrderId().isBlank() ||
                request.getRazorpayPaymentId() == null ||
                request.getRazorpayPaymentId().isBlank() ||
                request.getRazorpaySignature() == null ||
                request.getRazorpaySignature().isBlank()) {

            throw new IllegalArgumentException(
                    "Payment verification details are incomplete.");
        }

        Booking booking = bookingRepository
        .findByIdForUpdate(request.getBookingId())
        .orElseThrow(() ->
                new IllegalArgumentException("Booking not found."));

        if (!request.getRazorpayOrderId()
                .equals(booking.getRazorpayOrderId())) {

            throw new IllegalArgumentException(
                    "Order does not match this booking.");
        }

        if (booking.getPaymentAmount() == null) {
            throw new IllegalArgumentException(
                    "Payment amount not found.");
        }

        RazorpayClient razorpayClient =
                new RazorpayClient(keyId, keySecret);

        // VERIFY PAYMENT SIGNATURE
        JSONObject attributes = new JSONObject();

        attributes.put(
                "razorpay_order_id",
                request.getRazorpayOrderId());

        attributes.put(
                "razorpay_payment_id",
                request.getRazorpayPaymentId());

        attributes.put(
                "razorpay_signature",
                request.getRazorpaySignature());

        Utils.verifyPaymentSignature(attributes, keySecret);

        // FETCH PAYMENT DETAILS FROM RAZORPAY
        com.razorpay.Payment payment =
                razorpayClient.payments.fetch(
                        request.getRazorpayPaymentId());

        String paymentOrderId = payment.get("order_id");
String paymentStatus = payment.get("status");
String paymentCurrency = payment.get("currency");

Number paidAmount = payment.get("amount");

        if (!request.getRazorpayOrderId().equals(paymentOrderId)) {
            throw new IllegalArgumentException(
                    "Payment order mismatch.");
        }

        // VERIFY PAYMENT CURRENCY
if (!"INR".equals(paymentCurrency)) {
    throw new IllegalArgumentException(
            "Invalid payment currency. Only INR is accepted.");
}

        if (!"captured".equals(paymentStatus)) {
            throw new IllegalArgumentException(
                    "Payment has not been captured.");
        }

        if (paidAmount == null ||
                paidAmount.longValue() != booking.getPaymentAmount()) {

            throw new IllegalArgumentException(
                    "Payment amount mismatch.");
        }

        // CONFIRM BOOKING AND GENERATE QR TICKETS
        return bookingService.confirmPaidBooking(
                booking.getId(),
                request.getRazorpayOrderId(),
                request.getRazorpayPaymentId()
        );
    }
}
