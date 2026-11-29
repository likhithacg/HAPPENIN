
package com.happenin.backend.controller;

import com.happenin.backend.bookingdto.AttendeeResponse;
import com.happenin.backend.entity.Event;
import com.happenin.backend.organizerdto.OrganizerAnalyticsResponse;
import com.happenin.backend.service.OrganizerService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/organizer")
@CrossOrigin(origins = "*")
public class OrganizerController {

    private final OrganizerService organizerService;

    public OrganizerController(OrganizerService organizerService) {
        this.organizerService = organizerService;
    }

    @GetMapping("/{organizerId}/events")
    public ResponseEntity<?> getOrganizerEvents(
            @PathVariable Long organizerId
    ) {
        try {
            List<Event> events =
                    organizerService.getOrganizerEvents(organizerId);

            return ResponseEntity.ok(events);

        } catch (RuntimeException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(exception.getMessage());
        }
    }

    @GetMapping("/{organizerId}/events/{eventId}/attendees")
    public ResponseEntity<?> getEventAttendees(
            @PathVariable Long organizerId,
            @PathVariable Long eventId
    ) {
        try {
            List<AttendeeResponse> attendees =
                    organizerService.getEventAttendees(eventId, organizerId);

            return ResponseEntity.ok(attendees);

        } catch (RuntimeException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(exception.getMessage());
        }
    }

    // ORGANIZER ANALYTICS
    @GetMapping("/{organizerId}/analytics")
    public ResponseEntity<?> getOrganizerAnalytics(
            @PathVariable Long organizerId
    ) {
        try {
            OrganizerAnalyticsResponse analytics =
                    organizerService.getOrganizerAnalytics(organizerId);

            return ResponseEntity.ok(analytics);

        } catch (RuntimeException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(exception.getMessage());
        }
    }
}
