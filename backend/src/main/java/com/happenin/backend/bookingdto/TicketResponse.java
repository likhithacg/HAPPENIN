
package com.happenin.backend.bookingdto;

import java.time.LocalDateTime;

public class TicketResponse {

    private Long ticketId;
    private String ticketCode;
    private String qrCode;
    private String ticketStatus;

    private Long bookingId;
    private String eventTitle;
    private String attendeeName;
    private String eventLocation;
    private LocalDateTime eventDate;
    private LocalDateTime issuedAt;

    public TicketResponse(
            Long ticketId,
            String ticketCode,
            String qrCode,
            String ticketStatus,
            Long bookingId,
            String eventTitle,
            String attendeeName,
            String eventLocation,
            LocalDateTime eventDate,
            LocalDateTime issuedAt) {

        this.ticketId = ticketId;
        this.ticketCode = ticketCode;
        this.qrCode = qrCode;
        this.ticketStatus = ticketStatus;
        this.bookingId = bookingId;
        this.eventTitle = eventTitle;
        this.attendeeName = attendeeName;
        this.eventLocation = eventLocation;
        this.eventDate = eventDate;
        this.issuedAt = issuedAt;
    }

    public Long getTicketId() {
        return ticketId;
    }

    public String getTicketCode() {
        return ticketCode;
    }

    public String getQrCode() {
        return qrCode;
    }

    public String getTicketStatus() {
        return ticketStatus;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public String getAttendeeName() {
        return attendeeName;
    }

    public String getEventLocation() {
        return eventLocation;
    }

    public LocalDateTime getEventDate() {
        return eventDate;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }
}
