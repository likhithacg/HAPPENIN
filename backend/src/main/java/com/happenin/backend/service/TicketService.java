
package com.happenin.backend.service;

import com.happenin.backend.bookingdto.TicketResponse;
import com.happenin.backend.entity.Ticket;
import com.happenin.backend.entity.booking.Booking;
import com.happenin.backend.repository.TicketRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public List<TicketResponse> getTicketsByUser(Long userId) {

        return ticketRepository.findAll()
                .stream()
                .filter(ticket ->
                        ticket.getBooking().getUser().getId().equals(userId))
                .map(this::convertToResponse)
                .toList();
    }

    public List<TicketResponse> getTicketsByBooking(Long bookingId) {

        return ticketRepository.findByBookingId(bookingId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    private TicketResponse convertToResponse(Ticket ticket) {

        Booking booking = ticket.getBooking();

        return new TicketResponse(
                ticket.getId(),
                ticket.getTicketCode(),
                ticket.getQrCode(),
                ticket.getStatus().name(),
                booking.getId(),
                booking.getEvent().getTitle(),
                booking.getUser().getFullName(),
                booking.getEvent().getLocation(),
                booking.getEvent().getStartDateTime(),
                ticket.getIssuedAt()
        );
    }
}
