
package com.happenin.backend.controller;

import com.happenin.backend.bookingdto.BookingRequest;
import com.happenin.backend.bookingdto.BookingResponse;
import com.happenin.backend.service.BookingService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<?> createBooking(
            @RequestBody BookingRequest request) {
        try {
            BookingResponse response =
                    bookingService.createBooking(request);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BookingResponse>> getUserBookings(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                bookingService.getUserBookings(userId));
    }

    @PutMapping("/{bookingId}/cancel/{userId}")
    public ResponseEntity<?> cancelBooking(
            @PathVariable Long bookingId,
            @PathVariable Long userId) {
        try {
            BookingResponse response =
                    bookingService.cancelBooking(bookingId, userId);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
