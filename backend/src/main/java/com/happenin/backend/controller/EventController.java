package com.happenin.backend.controller;

import com.happenin.backend.eventdto.EventRequest;
import com.happenin.backend.eventdto.EventResponse;
import com.happenin.backend.service.EventService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
@CrossOrigin(origins = "*")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    // CREATE EVENT
    @PostMapping
    public ResponseEntity<?> createEvent(
            @RequestBody EventRequest request) {
        try {
            EventResponse response = eventService.createEvent(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // GET ALL PUBLISHED EVENTS
    @GetMapping
    public ResponseEntity<List<EventResponse>> getPublishedEvents() {
        return ResponseEntity.ok(eventService.getPublishedEvents());
    }

    // GET ORGANIZER EVENTS
    @GetMapping("/organizer/{organizerId}")
    public ResponseEntity<List<EventResponse>> getOrganizerEvents(
            @PathVariable Long organizerId) {
        return ResponseEntity.ok(
                eventService.getOrganizerEvents(organizerId));
    }


    // UPDATE EVENT
    @PutMapping("/{eventId}/organizer/{organizerId}")
    public ResponseEntity<?> updateEvent(
            @PathVariable Long eventId,
            @PathVariable Long organizerId,
            @RequestBody EventRequest request) {
        try {
            EventResponse response =
                    eventService.updateEvent(eventId, organizerId, request);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    // PUBLISH EVENT
    @PutMapping("/{eventId}/publish/{organizerId}")
    public ResponseEntity<?> publishEvent(
            @PathVariable Long eventId,
            @PathVariable Long organizerId) {
        try {
            EventResponse response =
                    eventService.publishEvent(eventId, organizerId);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}