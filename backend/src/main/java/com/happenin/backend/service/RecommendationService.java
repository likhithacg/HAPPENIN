
package com.happenin.backend.service;

import com.happenin.backend.entity.Event;
import com.happenin.backend.entity.booking.Booking;
import com.happenin.backend.repository.BookingRepository;
import com.happenin.backend.repository.EventRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;

    public RecommendationService(
            BookingRepository bookingRepository,
            EventRepository eventRepository) {
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
    }

    public List<Event> getRecommendations(Long userId) {

        // Get all bookings made by this attendee
        List<Booking> bookings =
                bookingRepository.findByUserId(userId);

        // Collect categories of previously booked events
        Set<String> preferredCategories = bookings.stream()
                .filter(booking -> booking.getEvent() != null)
                .map(booking -> booking.getEvent().getCategory())
                .filter(category -> category != null)
                .collect(Collectors.toSet());

        // Get all published events
        List<Event> publishedEvents =
                eventRepository.findByPublishedTrue();

        // Recommend events from preferred categories
        return publishedEvents.stream()
                .filter(event ->
                        preferredCategories.contains(event.getCategory()))
                .filter(event ->
                        bookings.stream().noneMatch(booking ->
                                booking.getEvent() != null
                                && booking.getEvent().getId()
                                        .equals(event.getId())))
                .collect(Collectors.toList());
    }
}
