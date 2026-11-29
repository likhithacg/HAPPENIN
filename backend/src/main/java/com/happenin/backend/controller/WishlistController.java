
package com.happenin.backend.controller;

import com.happenin.backend.service.WishlistService;
import com.happenin.backend.wishlistdto.WishlistResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wishlist")
@CrossOrigin(origins = "*")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    // Add an event to wishlist
    @PostMapping("/{userId}/{eventId}")
    public ResponseEntity<?> addToWishlist(
            @PathVariable Long userId,
            @PathVariable Long eventId
    ) {
        try {
            WishlistResponse response =
                    wishlistService.addToWishlist(userId, eventId);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // Get attendee wishlist
    @GetMapping("/{userId}")
    public ResponseEntity<?> getWishlist(
            @PathVariable Long userId
    ) {
        try {
            List<WishlistResponse> wishlist =
                    wishlistService.getWishlist(userId);

            return ResponseEntity.ok(wishlist);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // Remove an event from wishlist
    @DeleteMapping("/{userId}/{eventId}")
    public ResponseEntity<?> removeFromWishlist(
            @PathVariable Long userId,
            @PathVariable Long eventId
    ) {
        try {
            wishlistService.removeFromWishlist(userId, eventId);

            return ResponseEntity.ok(
                    Map.of("message", "Event removed from wishlist.")
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // Get wishlist count
    @GetMapping("/{userId}/count")
    public ResponseEntity<?> getWishlistCount(
            @PathVariable Long userId
    ) {
        try {
            return ResponseEntity.ok(
                    Map.of("count", wishlistService.getWishlistCount(userId))
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }
}
