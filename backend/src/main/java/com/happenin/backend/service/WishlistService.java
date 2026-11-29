
package com.happenin.backend.service;

import com.happenin.backend.entity.Event;
import com.happenin.backend.entity.User;
import com.happenin.backend.entity.Wishlist;
import com.happenin.backend.repository.EventRepository;
import com.happenin.backend.repository.UserRepository;
import com.happenin.backend.repository.WishlistRepository;
import com.happenin.backend.wishlistdto.WishlistResponse;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    public WishlistService(
            WishlistRepository wishlistRepository,
            UserRepository userRepository,
            EventRepository eventRepository
    ) {
        this.wishlistRepository = wishlistRepository;
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
    }

    @Transactional
    public WishlistResponse addToWishlist(Long userId, Long eventId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        if (!"ATTENDEE".equalsIgnoreCase(String.valueOf(user.getRole()))) {
            throw new IllegalArgumentException("Only attendees can use the wishlist.");
        }

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found."));

        if (!event.isPublished()) {
            throw new IllegalArgumentException("Only published events can be saved.");
        }

        if (wishlistRepository.existsByUserIdAndEventId(userId, eventId)) {
            throw new IllegalArgumentException("This event is already in your wishlist.");
        }

        Wishlist wishlist = new Wishlist();
        wishlist.setUser(user);
        wishlist.setEvent(event);

        Wishlist saved = wishlistRepository.save(wishlist);

        return convertToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<WishlistResponse> getWishlist(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        if (!"ATTENDEE".equalsIgnoreCase(String.valueOf(user.getRole()))) {
            throw new IllegalArgumentException("Only attendees can view a wishlist.");
        }

        return wishlistRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional
    public void removeFromWishlist(Long userId, Long eventId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        if (!"ATTENDEE".equalsIgnoreCase(String.valueOf(user.getRole()))) {
            throw new IllegalArgumentException("Only attendees can modify a wishlist.");
        }

        if (!wishlistRepository.existsByUserIdAndEventId(userId, eventId)) {
            throw new IllegalArgumentException("Event is not in your wishlist.");
        }

        wishlistRepository.deleteByUserIdAndEventId(userId, eventId);
    }

    @Transactional(readOnly = true)
    public long getWishlistCount(Long userId) {
        return wishlistRepository.countByUserId(userId);
    }

    private WishlistResponse convertToResponse(Wishlist wishlist) {

        Event event = wishlist.getEvent();

        return new WishlistResponse(
                wishlist.getId(),
                event.getId(),
                event.getTitle(),
                event.getCategory(),
                event.getDescription(),
                event.getLocation(),
                event.getPrice() != null
                        ? event.getPrice().doubleValue()
                        : 0.0,
                event.getCapacity(),
                event.getStartDateTime(),
                null,
                wishlist.getCreatedAt()
        );
    }
}
