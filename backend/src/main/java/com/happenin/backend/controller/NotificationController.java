
package com.happenin.backend.controller;

import com.happenin.backend.service.NotificationService;
import com.happenin.backend.notificationdto.NotificationResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<?> getNotifications(@PathVariable Long userId) {
        try {
            List<NotificationResponse> notifications =
                    notificationService.getNotifications(userId);

            return ResponseEntity.ok(notifications);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/{userId}/unread")
    public ResponseEntity<?> getUnreadNotifications(@PathVariable Long userId) {
        try {
            return ResponseEntity.ok(
                    notificationService.getUnreadNotifications(userId));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/{userId}/count")
    public ResponseEntity<?> getUnreadCount(@PathVariable Long userId) {
        try {
            return ResponseEntity.ok(
                    Map.of("count", notificationService.getUnreadCount(userId)));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{userId}/{notificationId}/read")
    public ResponseEntity<?> markAsRead(
            @PathVariable Long userId,
            @PathVariable Long notificationId) {

        try {
            notificationService.markAsRead(userId, notificationId);

            return ResponseEntity.ok(
                    Map.of("message", "Notification marked as read."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{userId}/read-all")
    public ResponseEntity<?> markAllAsRead(@PathVariable Long userId) {
        try {
            notificationService.markAllAsRead(userId);

            return ResponseEntity.ok(
                    Map.of("message", "All notifications marked as read."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }
}
