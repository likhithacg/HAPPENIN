
package com.happenin.backend.controller;

import com.happenin.backend.reviewdto.ReviewRequest;
import com.happenin.backend.reviewdto.ReviewResponse;
import com.happenin.backend.service.ReviewService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "*")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // SUBMIT REVIEW
    @PostMapping("/events/{eventId}")
    public ResponseEntity<?> submitReview(
            @PathVariable Long eventId,
            @RequestBody ReviewRequest request) {

        try {
            return ResponseEntity.ok(
                    reviewService.submitReview(eventId, request));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", exception.getMessage()));
        }
    }

    // GET EVENT REVIEWS
    @GetMapping("/events/{eventId}")
    public ResponseEntity<?> getEventReviews(
            @PathVariable Long eventId) {

        try {
            List<ReviewResponse> reviews =
                    reviewService.getEventReviews(eventId);

            return ResponseEntity.ok(reviews);

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", exception.getMessage()));
        }
    }

    // GET AVERAGE RATING
    @GetMapping("/events/{eventId}/rating")
    public ResponseEntity<?> getAverageRating(
            @PathVariable Long eventId) {

        try {
            return ResponseEntity.ok(
                    Map.of(
                            "eventId", eventId,
                            "averageRating",
                            reviewService.getAverageRating(eventId),
                            "reviewCount",
                            reviewService.getReviewCount(eventId)
                    ));

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", exception.getMessage()));
        }
    }

    // ORGANIZER VIEW EVENT REVIEWS
    @GetMapping("/organizer/{organizerId}/events/{eventId}")
    public ResponseEntity<?> getOrganizerEventReviews(
            @PathVariable Long organizerId,
            @PathVariable Long eventId) {

        try {
            return ResponseEntity.ok(
                    reviewService.getOrganizerEventReviews(
                            eventId, organizerId));

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", exception.getMessage()));
        }
    }

    // ADMIN VIEW ALL REVIEWS
    @GetMapping("/admin/{adminId}")
    public ResponseEntity<?> getAllReviews(
            @PathVariable Long adminId) {

        try {
            return ResponseEntity.ok(
                    reviewService.getAllReviews(adminId));

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", exception.getMessage()));
        }
    }
}
