
package com.happenin.backend.service;

import com.happenin.backend.entity.Event;
import com.happenin.backend.entity.Review;
import com.happenin.backend.entity.User;
import com.happenin.backend.entity.UserRole;
import com.happenin.backend.repository.BookingRepository;
import com.happenin.backend.repository.EventRepository;
import com.happenin.backend.repository.ReviewRepository;
import com.happenin.backend.repository.UserRepository;
import com.happenin.backend.reviewdto.ReviewRequest;
import com.happenin.backend.reviewdto.ReviewResponse;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            BookingRepository bookingRepository,
            EventRepository eventRepository,
            UserRepository userRepository) {

        this.reviewRepository = reviewRepository;
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    // SUBMIT REVIEW
    @Transactional
    public ReviewResponse submitReview(Long eventId, ReviewRequest request) {

        if (request.getUserId() == null) {
            throw new IllegalArgumentException("User ID is required.");
        }

        if (request.getRating() == null ||
                request.getRating() < 1 ||
                request.getRating() > 5) {
            throw new IllegalArgumentException(
                    "Rating must be between 1 and 5 stars.");
        }

        if (request.getComment() != null &&
                request.getComment().length() > 1000) {
            throw new IllegalArgumentException(
                    "Review cannot exceed 1000 characters.");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found."));

        if (user.getRole() != UserRole.ATTENDEE) {
            throw new IllegalArgumentException(
                    "Only attendees can submit reviews.");
        }

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Event not found."));

        boolean hasConfirmedBooking =
                bookingRepository.existsByUserIdAndEventIdAndBookingStatus(
                        user.getId(), eventId, "CONFIRMED");

        if (!hasConfirmedBooking) {
            throw new IllegalArgumentException(
                    "You must have a confirmed booking to review this event.");
        }

        if (reviewRepository.existsByUserIdAndEventId(
                user.getId(), eventId)) {
            throw new IllegalArgumentException(
                    "You have already reviewed this event.");
        }

        Review review = new Review();
        review.setEvent(event);
        review.setUser(user);
        review.setRating(request.getRating());
        review.setComment(
                request.getComment() == null
                        ? null
                        : request.getComment().trim());

        Review saved = reviewRepository.save(review);

        return toResponse(saved);
    }

    // GET REVIEWS FOR AN EVENT
    @Transactional(readOnly = true)
    public List<ReviewResponse> getEventReviews(Long eventId) {

        if (!eventRepository.existsById(eventId)) {
            throw new IllegalArgumentException("Event not found.");
        }

        return reviewRepository
                .findByEventIdOrderByCreatedAtDesc(eventId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // GET AVERAGE RATING
    @Transactional(readOnly = true)
    public Double getAverageRating(Long eventId) {

        if (!eventRepository.existsById(eventId)) {
            throw new IllegalArgumentException("Event not found.");
        }

        Double average = reviewRepository.getAverageRating(eventId);

        return average == null ? 0.0 : average;
    }

    // GET REVIEW COUNT
    @Transactional(readOnly = true)
    public long getReviewCount(Long eventId) {
        return reviewRepository.countByEventId(eventId);
    }

    // GET ALL REVIEWS FOR ADMIN
    @Transactional(readOnly = true)
    public List<ReviewResponse> getAllReviews(Long adminId) {

        User admin = userRepository.findById(adminId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Admin not found."));

        if (admin.getRole() != UserRole.ADMIN) {
            throw new IllegalArgumentException(
                    "Only administrators can view all reviews.");
        }

        return reviewRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // GET REVIEWS FOR ORGANIZER'S EVENT
    @Transactional(readOnly = true)
    public List<ReviewResponse> getOrganizerEventReviews(
            Long eventId, Long organizerId) {

        User organizer = userRepository.findById(organizerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found."));

        if (organizer.getRole() != UserRole.ORGANIZER &&
                organizer.getRole() != UserRole.ADMIN) {
            throw new IllegalArgumentException(
                    "Organizer access required.");
        }

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Event not found."));

        if (organizer.getRole() == UserRole.ORGANIZER &&
                !event.getOrganizer().getId().equals(organizerId)) {
            throw new IllegalArgumentException(
                    "You cannot view reviews for another organizer's event.");
        }

        return reviewRepository
                .findByEventIdOrderByCreatedAtDesc(eventId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // CONVERT ENTITY TO RESPONSE
    private ReviewResponse toResponse(Review review) {

        return new ReviewResponse(
                review.getId(),
                review.getEvent().getId(),
                review.getEvent().getTitle(),
                review.getUser().getId(),
                review.getUser().getFullName(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt()
        );
    }
}
