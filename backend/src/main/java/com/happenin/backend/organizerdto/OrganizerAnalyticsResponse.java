
package com.happenin.backend.organizerdto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class OrganizerAnalyticsResponse {

    private long totalBookings;
    private long ticketsSold;
    private BigDecimal totalRevenue;

    private List<EventAnalytics> eventAnalytics;
    private List<DailyBookingStats> bookingTrends;

    public OrganizerAnalyticsResponse(
            long totalBookings,
            long ticketsSold,
            BigDecimal totalRevenue,
            List<EventAnalytics> eventAnalytics,
            List<DailyBookingStats> bookingTrends) {

        this.totalBookings = totalBookings;
        this.ticketsSold = ticketsSold;
        this.totalRevenue = totalRevenue;
        this.eventAnalytics = eventAnalytics;
        this.bookingTrends = bookingTrends;
    }

    public long getTotalBookings() {
        return totalBookings;
    }

    public long getTicketsSold() {
        return ticketsSold;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public List<EventAnalytics> getEventAnalytics() {
        return eventAnalytics;
    }

    public List<DailyBookingStats> getBookingTrends() {
        return bookingTrends;
    }

    public static class EventAnalytics {

        private Long eventId;
        private String eventTitle;
        private long totalBookings;
        private long ticketsSold;
        private BigDecimal revenue;

        public EventAnalytics(
                Long eventId,
                String eventTitle,
                long totalBookings,
                long ticketsSold,
                BigDecimal revenue) {

            this.eventId = eventId;
            this.eventTitle = eventTitle;
            this.totalBookings = totalBookings;
            this.ticketsSold = ticketsSold;
            this.revenue = revenue;
        }

        public Long getEventId() {
            return eventId;
        }

        public String getEventTitle() {
            return eventTitle;
        }

        public long getTotalBookings() {
            return totalBookings;
        }

        public long getTicketsSold() {
            return ticketsSold;
        }

        public BigDecimal getRevenue() {
            return revenue;
        }
    }

    public static class DailyBookingStats {

        private LocalDate date;
        private long bookings;

        public DailyBookingStats(LocalDate date, long bookings) {
            this.date = date;
            this.bookings = bookings;
        }

        public LocalDate getDate() {
            return date;
        }

        public long getBookings() {
            return bookings;
        }
    }
}
