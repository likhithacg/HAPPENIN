
package com.happenin.backend.wishlistdto;

import java.time.LocalDateTime;

public class WishlistResponse {

    private Long wishlistId;
    private Long eventId;
    private String title;
    private String category;
    private String description;
    private String location;
    private Double price;
    private Integer capacity;
    private LocalDateTime startDateTime;
    private String imageUrl;
    private LocalDateTime savedAt;

    public WishlistResponse(
            Long wishlistId,
            Long eventId,
            String title,
            String category,
            String description,
            String location,
            Double price,
            Integer capacity,
            LocalDateTime startDateTime,
            String imageUrl,
            LocalDateTime savedAt
    ) {
        this.wishlistId = wishlistId;
        this.eventId = eventId;
        this.title = title;
        this.category = category;
        this.description = description;
        this.location = location;
        this.price = price;
        this.capacity = capacity;
        this.startDateTime = startDateTime;
        this.imageUrl = imageUrl;
        this.savedAt = savedAt;
    }

    public Long getWishlistId() {
        return wishlistId;
    }

    public Long getEventId() {
        return eventId;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public Double getPrice() {
        return price;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public LocalDateTime getSavedAt() {
        return savedAt;
    }
}
