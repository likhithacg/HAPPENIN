package com.happenin.backend.eventdto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class EventResponse {

    private Long id;
    private String title;
    private String description;
    private String category;
    private String location;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private BigDecimal price;
    private Integer capacity;
    private boolean published;
    private String organizerName;

    public EventResponse(Long id, String title, String description,
            String category, String location,
            LocalDateTime startDateTime, LocalDateTime endDateTime,
            BigDecimal price, Integer capacity,
            boolean published, String organizerName) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.location = location;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.price = price;
        this.capacity = capacity;
        this.published = published;
        this.organizerName = organizerName;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public String getLocation() {
        return location;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public boolean isPublished() {
        return published;
    }

    public String getOrganizerName() {
        return organizerName;
    }
}