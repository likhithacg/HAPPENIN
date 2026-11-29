
package com.happenin.backend.controller;

import com.happenin.backend.bookingdto.TicketResponse;
import com.happenin.backend.service.TicketService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@CrossOrigin(origins = "*")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TicketResponse>> getUserTickets(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                ticketService.getTicketsByUser(userId));
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<List<TicketResponse>> getBookingTickets(
            @PathVariable Long bookingId) {

        return ResponseEntity.ok(
                ticketService.getTicketsByBooking(bookingId));
    }
}
