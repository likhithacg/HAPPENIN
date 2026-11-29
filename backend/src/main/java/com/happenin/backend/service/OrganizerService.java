
package com.happenin.backend.service;

import com.happenin.backend.bookingdto.AttendeeResponse;
import com.happenin.backend.entity.Event;
import com.happenin.backend.entity.Ticket;
import com.happenin.backend.entity.User;
import com.happenin.backend.entity.UserRole;
import com.happenin.backend.entity.booking.Booking;
import com.happenin.backend.organizerdto.OrganizerAnalyticsResponse;
import com.happenin.backend.repository.BookingRepository;
import com.happenin.backend.repository.EventRepository;
import com.happenin.backend.repository.TicketRepository;
import com.happenin.backend.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class OrganizerService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public OrganizerService(
            BookingRepository bookingRepository,
            EventRepository eventRepository,
            TicketRepository ticketRepository,
            UserRepository userRepository
    ) {
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<AttendeeResponse> getEventAttendees(Long eventId, Long organizerId) {

        User organizer = userRepository.findById(organizerId)
                .orElseThrow(() -> new RuntimeException("Organizer not found."));

        if (organizer.getRole() != UserRole.ORGANIZER &&
                organizer.getRole() != UserRole.ADMIN) {
            throw new RuntimeException("Only organizers and admins can view attendees.");
        }

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found."));

        if (organizer.getRole() == UserRole.ORGANIZER &&
                !event.getOrganizer().getId().equals(organizerId)) {
            throw new RuntimeException("You cannot view attendees for another organizer's event.");
        }

        List<Booking> bookings = bookingRepository.findByEventId(eventId);
        List<AttendeeResponse> attendees = new ArrayList<>();

        for (Booking booking : bookings) {
            List<Ticket> tickets = ticketRepository.findByBookingId(booking.getId());

            if (tickets.isEmpty()) {
                attendees.add(new AttendeeResponse(
                        booking.getId(),
                        booking.getUser().getId(),
                        booking.getUser().getFullName(),
                        booking.getUser().getEmail(),
                        event.getTitle(),
                        booking.getTicketCount(),
                        booking.getBookingStatus(),
                        booking.getBookingDate(),
                        null,
                        "NOT_GENERATED"
                ));
            } else {
                for (Ticket ticket : tickets) {
                    attendees.add(new AttendeeResponse(
                            booking.getId(),
                            booking.getUser().getId(),
                            booking.getUser().getFullName(),
                            booking.getUser().getEmail(),
                            event.getTitle(),
                            booking.getTicketCount(),
                            booking.getBookingStatus(),
                            booking.getBookingDate(),
                            ticket.getTicketCode(),
                            ticket.getStatus().name()
                    ));
                }
            }
        }

        return attendees;
    }

    @Transactional(readOnly = true)
    public List<Event> getOrganizerEvents(Long organizerId) {

        User organizer = userRepository.findById(organizerId)
                .orElseThrow(() -> new RuntimeException("Organizer not found."));

        if (organizer.getRole() != UserRole.ORGANIZER &&
                organizer.getRole() != UserRole.ADMIN) {
            throw new RuntimeException("Only organizers and admins can view these events.");
        }

        if (organizer.getRole() == UserRole.ADMIN) {
            return eventRepository.findAll();
        }

        return eventRepository.findByOrganizerId(organizerId);
    }

    // ORGANIZER ANALYTICS
    @Transactional(readOnly = true)
    public OrganizerAnalyticsResponse getOrganizerAnalytics(Long organizerId) {

        User organizer = userRepository.findById(organizerId)
                .orElseThrow(() -> new RuntimeException("Organizer not found."));

        if (organizer.getRole() != UserRole.ORGANIZER &&
                organizer.getRole() != UserRole.ADMIN) {
            throw new RuntimeException("Only organizers and admins can view analytics.");
        }

        List<Event> events;

        if (organizer.getRole() == UserRole.ADMIN) {
            events = eventRepository.findAll();
        } else {
            events = eventRepository.findByOrganizerId(organizerId);
        }

        long totalBookings = 0;
        long totalTicketsSold = 0;

        BigDecimal totalRevenuePaise = BigDecimal.ZERO;

        List<OrganizerAnalyticsResponse.EventAnalytics> eventAnalytics =
                new ArrayList<>();

        Map<LocalDate, Long> dailyBookings = new TreeMap<>();

        LocalDate today = LocalDate.now();
        LocalDate sevenDaysAgo = today.minusDays(6);

        // Initialize the last seven days with zero bookings
        for (int i = 0; i < 7; i++) {
            dailyBookings.put(sevenDaysAgo.plusDays(i), 0L);
        }

        for (Event event : events) {

            List<Booking> bookings =
                    bookingRepository.findByEventId(event.getId());

            long eventBookings = 0;
            long eventTickets = 0;

            BigDecimal eventRevenuePaise = BigDecimal.ZERO;

            for (Booking booking : bookings) {

                // Count only confirmed bookings
                if (!"CONFIRMED".equalsIgnoreCase(
                        booking.getBookingStatus())) {
                    continue;
                }

                eventBookings++;

                int ticketCount = booking.getTicketCount() == null
                        ? 0
                        : booking.getTicketCount();

                eventTickets += ticketCount;

                if (booking.getPaymentAmount() != null) {
                    BigDecimal payment = BigDecimal.valueOf(
                            booking.getPaymentAmount()
                    );

                    eventRevenuePaise =
                            eventRevenuePaise.add(payment);
                }

                if (booking.getBookingDate() != null) {

                    LocalDate bookingDate =
                            booking.getBookingDate().toLocalDate();

                    if (!bookingDate.isBefore(sevenDaysAgo)
                            && !bookingDate.isAfter(today)) {

                        dailyBookings.put(
                                bookingDate,
                                dailyBookings.get(bookingDate) + 1
                        );
                    }
                }
            }

            totalBookings += eventBookings;
            totalTicketsSold += eventTickets;

            totalRevenuePaise =
                    totalRevenuePaise.add(eventRevenuePaise);

            eventAnalytics.add(
                    new OrganizerAnalyticsResponse.EventAnalytics(
                            event.getId(),
                            event.getTitle(),
                            eventBookings,
                            eventTickets,
                            eventRevenuePaise.movePointLeft(2)
                    )
            );
        }

        List<OrganizerAnalyticsResponse.DailyBookingStats> trends =
                new ArrayList<>();

        for (Map.Entry<LocalDate, Long> entry : dailyBookings.entrySet()) {
            trends.add(
                    new OrganizerAnalyticsResponse.DailyBookingStats(
                            entry.getKey(),
                            entry.getValue()
                    )
            );
        }

        return new OrganizerAnalyticsResponse(
                totalBookings,
                totalTicketsSold,
                totalRevenuePaise.movePointLeft(2),
                eventAnalytics,
                trends
        );
    }
}
