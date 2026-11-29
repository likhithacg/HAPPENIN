
package com.happenin.backend.reviewdto;

import java.time.LocalDateTime;

public class ReviewResponse {

    private Long id;
    private Long eventId;
    private String eventTitle;
    private Long userId;
    private String attendeeName;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;

    public ReviewResponse(
            Long id,
            Long eventId,
            String eventTitle,
            Long userId,
            String attendeeName,
            Integer rating,
            String comment,
            LocalDateTime createdAt) {

        this.id = id;
        this.eventId = eventId;
        this.eventTitle = eventTitle;
        this.userId = userId;
        this.attendeeName = attendeeName;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public Long getEventId() { return eventId; }
    public String getEventTitle() { return eventTitle; }
    public Long getUserId() { return userId; }
    public String getAttendeeName() { return attendeeName; }
    public Integer getRating() { return rating; }
    public String getComment() { return comment; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
