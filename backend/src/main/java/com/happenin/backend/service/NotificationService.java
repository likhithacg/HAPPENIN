
package com.happenin.backend.service;

import com.happenin.backend.entity.Notification;
import com.happenin.backend.entity.User;
import com.happenin.backend.entity.Event;
import com.happenin.backend.repository.NotificationRepository;
import com.happenin.backend.repository.UserRepository;
import com.happenin.backend.repository.EventRepository;
import com.happenin.backend.notificationdto.NotificationResponse;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository,
            EventRepository eventRepository) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
    }

    @Transactional
    public NotificationResponse createNotification(
            Long userId, Long eventId, String title,
            String message, String type) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        Notification notification = new Notification();
        notification.setUser(user);

        if (eventId != null) {
            Event event = eventRepository.findById(eventId)
                    .orElseThrow(() -> new IllegalArgumentException("Event not found."));
            notification.setEvent(event);
        }

        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setRead(false);

        return convertToResponse(notificationRepository.save(notification));
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotifications(Long userId) {
        validateUser(userId);

        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::convertToResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getUnreadNotifications(Long userId) {
        validateUser(userId);

        return notificationRepository
                .findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId)
                .stream().map(this::convertToResponse).toList();
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        validateUser(userId);
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Transactional
    public void markAsRead(Long userId, Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found."));

        if (!notification.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("You cannot access this notification.");
        }

        notification.setRead(true);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        validateUser(userId);

        List<Notification> notifications =
                notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);

        notifications.forEach(notification -> notification.setRead(true));
    }

    private void validateUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("User not found.");
        }
    }

    private NotificationResponse convertToResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getEvent() != null
                        ? notification.getEvent().getId() : null,
                notification.getTitle(),
                notification.getMessage(),
                notification.getType(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }
}
