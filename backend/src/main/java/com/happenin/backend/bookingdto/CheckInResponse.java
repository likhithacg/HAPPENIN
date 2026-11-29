
package com.happenin.backend.bookingdto;

public class CheckInResponse {

    private boolean success;
    private String status;
    private String message;
    private String ticketCode;
    private String attendeeName;
    private String eventTitle;

    public CheckInResponse() {
    }

    public CheckInResponse(
            boolean success,
            String status,
            String message,
            String ticketCode,
            String attendeeName,
            String eventTitle
    ) {
        this.success = success;
        this.status = status;
        this.message = message;
        this.ticketCode = ticketCode;
        this.attendeeName = attendeeName;
        this.eventTitle = eventTitle;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public String getTicketCode() {
        return ticketCode;
    }

    public String getAttendeeName() {
        return attendeeName;
    }

    public String getEventTitle() {
        return eventTitle;
    }
}
