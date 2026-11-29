
package com.happenin.backend.service;

import com.happenin.backend.entity.Event;
import com.happenin.backend.entity.User;
import com.happenin.backend.entity.booking.Booking;
import com.happenin.backend.repository.BookingRepository;
import com.happenin.backend.repository.NotificationRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventReminderScheduler {

    private final BookingRepository bookingRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationService notificationService;

    public EventReminderScheduler(
            BookingRepository bookingRepository,
            NotificationRepository notificationRepository,
            NotificationService notificationService) {

        this.bookingRepository = bookingRepository;
        this.notificationRepository = notificationRepository;
        this.notificationService = notificationService;
    }

    // CHECK FOR EVENT REMINDERS EVERY MINUTE
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void sendEventReminders() {

        LocalDateTime now = LocalDateTime.now();

        List<Booking> bookings =
                bookingRepository.findByBookingStatus("CONFIRMED");

        for (Booking booking : bookings) {

            Event event = booking.getEvent();
            User user = booking.getUser();

            if (event == null || user == null ||
                    event.getStartDateTime() == null) {
                continue;
            }

            LocalDateTime eventStart = event.getStartDateTime();

            // Ignore events that have already started
            if (!eventStart.isAfter(now)) {
                continue;
            }

            // 24-HOUR REMINDER
            LocalDateTime reminder24Hours =
                    eventStart.minusHours(24);

            if (!now.isBefore(reminder24Hours)
                    && now.isBefore(eventStart.minusHours(1))) {

                sendReminderIfNotExists(
                        user.getId(),
                        event,
                        "EVENT_REMINDER_24H",
                        "Your event is tomorrow! ⏰",
                        "Reminder: " + event.getTitle()
                                + " starts in approximately 24 hours. "
                                + "Get ready for your experience!"
                );
            }

            // 1-HOUR REMINDER
            LocalDateTime reminder1Hour =
                    eventStart.minusHours(1);

            if (!now.isBefore(reminder1Hour)) {

                sendReminderIfNotExists(
                        user.getId(),
                        event,
                        "EVENT_REMINDER_1H",
                        "Your event starts in 1 hour! 🎉",
                        event.getTitle()
                                + " starts in approximately 1 hour. "
                                + "Don't miss it!"
                );
            }
        }
    }

    private void sendReminderIfNotExists(
            Long userId,
            Event event,
            String type,
            String title,
            String message) {

        boolean alreadySent =
                notificationRepository
                        .existsByUserIdAndEventIdAndType(
                                userId,
                                event.getId(),
                                type
                        );

        if (!alreadySent) {

            notificationService.createNotification(
                    userId,
                    event.getId(),
                    title,
                    message,
                    type
            );
        }
    }
}
