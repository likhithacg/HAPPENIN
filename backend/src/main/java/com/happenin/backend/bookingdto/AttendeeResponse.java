
package com.happenin.backend.bookingdto;

import java.time.LocalDateTime;

public class AttendeeResponse {

    private Long bookingId;
    private Long attendeeId;
    private String attendeeName;
    private String attendeeEmail;
    private String eventTitle;
    private Integer ticketCount;
    private String bookingStatus;
    private LocalDateTime bookingDate;
    private String ticketCode;
    private String ticketStatus;

    public AttendeeResponse() {
    }

    public AttendeeResponse(
            Long bookingId,
            Long attendeeId,
            String attendeeName,
            String attendeeEmail,
            String eventTitle,
            Integer ticketCount,
            String bookingStatus,
            LocalDateTime bookingDate,
            String ticketCode,
            String ticketStatus
    ) {
        this.bookingId = bookingId;
        this.attendeeId = attendeeId;
        this.attendeeName = attendeeName;
        this.attendeeEmail = attendeeEmail;
        this.eventTitle = eventTitle;
        this.ticketCount = ticketCount;
        this.bookingStatus = bookingStatus;
        this.bookingDate = bookingDate;
        this.ticketCode = ticketCode;
        this.ticketStatus = ticketStatus;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public Long getAttendeeId() {
        return attendeeId;
    }

    public String getAttendeeName() {
        return attendeeName;
    }

    public String getAttendeeEmail() {
        return attendeeEmail;
    }

    public String getEventTitle() {
        return eventTitle;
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

    public String getTicketCode() {
        return ticketCode;
    }

    public String getTicketStatus() {
        return ticketStatus;
    }
}
