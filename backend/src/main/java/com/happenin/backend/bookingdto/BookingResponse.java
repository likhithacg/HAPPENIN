package com.happenin.backend.bookingdto;

import java.time.LocalDateTime;

public class BookingResponse {

    private Long bookingId;
    private Long eventId;
    private String eventTitle;
    private String attendeeName;
    private Integer ticketCount;
    private String bookingStatus;
    private LocalDateTime bookingDate;

    public BookingResponse(Long bookingId, Long eventId,
            String eventTitle, String attendeeName,
            Integer ticketCount, String bookingStatus,
            LocalDateTime bookingDate) {

        this.bookingId = bookingId;
        this.eventId = eventId;
        this.eventTitle = eventTitle;
        this.attendeeName = attendeeName;
        this.ticketCount = ticketCount;
        this.bookingStatus = bookingStatus;
        this.bookingDate = bookingDate;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public Long getEventId() {
        return eventId;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public String getAttendeeName() {
        return attendeeName;
    }

    public Integer getTicketCount() {
        return ticketCount;
    }

    public String getBookingStatus() {
        return bookingStatus;
    }

    public LocalDateTime getBookingDate() {
        return bookingDate;
    }
}