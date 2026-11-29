
package com.happenin.backend.service;

import com.happenin.backend.bookingdto.CheckInResponse;
import com.happenin.backend.entity.Event;
import com.happenin.backend.entity.Ticket;
import com.happenin.backend.entity.TicketStatus;
import com.happenin.backend.entity.User;
import com.happenin.backend.entity.UserRole;
import com.happenin.backend.repository.EventRepository;
import com.happenin.backend.repository.TicketRepository;
import com.happenin.backend.repository.UserRepository;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class CheckInService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    public CheckInService(
            TicketRepository ticketRepository,
            UserRepository userRepository,
            EventRepository eventRepository
    ) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
    }

    @Transactional
    public CheckInResponse checkIn(String ticketCode, Long scannerId) {

        if (ticketCode == null || ticketCode.isBlank() || scannerId == null) {
            return response(false, "INVALID",
                    "Ticket code or scanner information is missing.",
                    ticketCode, null, null);
        }

        Ticket ticket = ticketRepository.findByTicketCode(ticketCode.trim())
                .orElse(null);

        if (ticket == null) {
            return response(false, "INVALID",
                    "Ticket does not exist.",
                    ticketCode, null, null);
        }

        User scanner = userRepository.findById(scannerId).orElse(null);

        if (scanner == null ||
                (scanner.getRole() != UserRole.ORGANIZER &&
                 scanner.getRole() != UserRole.ADMIN)) {

            return response(false, "UNAUTHORIZED",
                    "Only organizers and admins can check in tickets.",
                    ticketCode, null, null);
        }

        Event event = ticket.getBooking().getEvent();

        if (scanner.getRole() == UserRole.ORGANIZER) {

            boolean ownsEvent = eventRepository
                    .findByIdAndOrganizerId(event.getId(), scannerId)
                    .isPresent();

            if (!ownsEvent) {
                return response(false, "UNAUTHORIZED",
                        "You cannot check in tickets for this event.",
                        ticketCode, null, event.getTitle());
            }
        }

        String attendeeName =
                ticket.getBooking().getUser().getFullName();

        // Booking must be confirmed before ticket check-in.
        if (!"CONFIRMED".equalsIgnoreCase(
                ticket.getBooking().getBookingStatus())) {

            return response(false, "INVALID",
                    "This booking is not confirmed.",
                    ticketCode, attendeeName, event.getTitle());
        }

        // Reject cancelled tickets.
        if (ticket.getStatus() == TicketStatus.CANCELLED) {
            return response(false, "CANCELLED",
                    "This ticket has been cancelled.",
                    ticketCode, attendeeName, event.getTitle());
        }

        // Prevent duplicate check-in.
        if (ticket.getStatus() == TicketStatus.USED) {
            return response(false, "ALREADY_USED",
                    "This ticket has already been checked in.",
                    ticketCode, attendeeName, event.getTitle());
        }

        // Only VALID tickets can be checked in.
        if (ticket.getStatus() != TicketStatus.VALID) {
            return response(false, "INVALID",
                    "This ticket is not valid.",
                    ticketCode, attendeeName, event.getTitle());
        }

        // Mark ticket as used.
        ticket.setStatus(TicketStatus.USED);
        ticketRepository.save(ticket);

        return response(true, "CHECKED_IN",
                "Ticket verified. Entry allowed!",
                ticketCode, attendeeName, event.getTitle());
    }

    private CheckInResponse response(
            boolean success,
            String status,
            String message,
            String ticketCode,
            String attendeeName,
            String eventTitle
    ) {
        return new CheckInResponse(
                success,
                status,
                message,
                ticketCode,
                attendeeName,
                eventTitle
        );
    }
}
