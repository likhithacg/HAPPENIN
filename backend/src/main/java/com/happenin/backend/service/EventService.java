
package com.happenin.backend.service;

import com.happenin.backend.entity.Event;
import com.happenin.backend.entity.User;
import com.happenin.backend.entity.UserRole;
import com.happenin.backend.entity.booking.Booking;
import com.happenin.backend.repository.EventRepository;
import com.happenin.backend.repository.UserRepository;
import com.happenin.backend.repository.BookingRepository;
import com.happenin.backend.repository.NotificationRepository;
import com.happenin.backend.eventdto.EventRequest;
import com.happenin.backend.eventdto.EventResponse;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final NotificationService notificationService;

    public EventService(
            EventRepository eventRepository,
            UserRepository userRepository,
            BookingRepository bookingRepository,
            NotificationService notificationService) {

        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.notificationService = notificationService;
    }

    // CREATE EVENT
    public EventResponse createEvent(EventRequest request) {

        User organizer = userRepository.findById(request.getOrganizerId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Organizer not found!"));

        if (organizer.getRole() != UserRole.ORGANIZER) {
            throw new IllegalArgumentException(
                    "Only organizers can create events!");
        }

        Event event = new Event();

        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setCategory(request.getCategory());
        event.setLocation(request.getLocation());
        event.setStartDateTime(request.getStartDateTime());
        event.setEndDateTime(request.getEndDateTime());
        event.setPrice(request.getPrice());
        event.setCapacity(request.getCapacity());
        event.setOrganizer(organizer);

        Event savedEvent = eventRepository.save(event);

        return convertToResponse(savedEvent);
    }

    // UPDATE EVENT AND NOTIFY CONFIRMED ATTENDEES
    public EventResponse updateEvent(
            Long eventId,
            Long organizerId,
            EventRequest request) {

        Event event = eventRepository
                .findByIdAndOrganizerId(eventId, organizerId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Event not found for this organizer!"));

        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setCategory(request.getCategory());
        event.setLocation(request.getLocation());
        event.setStartDateTime(request.getStartDateTime());
        event.setEndDateTime(request.getEndDateTime());
        event.setPrice(request.getPrice());
        event.setCapacity(request.getCapacity());

        Event updatedEvent = eventRepository.save(event);

        List<Booking> bookings =
                bookingRepository.findByEventId(eventId);

        for (Booking booking : bookings) {

            if ("CONFIRMED".equals(booking.getBookingStatus())) {

                notificationService.createNotification(
                        booking.getUser().getId(),
                        updatedEvent.getId(),
                        "Event Updated! 📢",
                        "The organizer has updated the details of "
                                + updatedEvent.getTitle()
                                + ". Please check the latest event details.",
                        "EVENT_UPDATED"
                );
            }
        }

        return convertToResponse(updatedEvent);
    }

    // GET ALL PUBLISHED EVENTS
    public List<EventResponse> getPublishedEvents() {

        return eventRepository.findByPublishedTrue()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // GET ORGANIZER EVENTS
    public List<EventResponse> getOrganizerEvents(Long organizerId) {

        return eventRepository.findByOrganizerId(organizerId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // PUBLISH EVENT
    public EventResponse publishEvent(Long eventId, Long organizerId) {

        Event event = eventRepository
                .findByIdAndOrganizerId(eventId, organizerId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Event not found for this organizer!"));

        event.setPublished(true);

        Event updatedEvent = eventRepository.save(event);

        return convertToResponse(updatedEvent);
    }

    // CONVERT EVENT TO RESPONSE
    private EventResponse convertToResponse(Event event) {

        return new EventResponse(
                event.getId(),
                event.getTitle(),
                event.getDescription(),
                event.getCategory(),
                event.getLocation(),
                event.getStartDateTime(),
                event.getEndDateTime(),
                event.getPrice(),
                event.getCapacity(),
                event.isPublished(),
                event.getOrganizer().getFullName()
        );
    }
}
