package com.etherium.roaster_management.controller;

import com.etherium.roaster_management.entity.Notification;
import com.etherium.roaster_management.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    // 1. Employee views unread notifications
    @GetMapping("/unread")
    @PreAuthorize("hasRole('ROLE_EMPLOYEE')")
    public ResponseEntity<List<Notification>> getUnreadNotifications(@RequestParam Long employeeId) {
        List<Notification> unreadNotifications = notificationService.getUnreadNotifications(employeeId);
        return ResponseEntity.ok(unreadNotifications);
    }

    // 2. Employee marks notifications as read
    @PutMapping("/mark-read")
    @PreAuthorize("hasRole('ROLE_EMPLOYEE')")
    public ResponseEntity<Void> markNotificationsAsRead(@RequestParam Long employeeId) {
        notificationService.markNotificationsAsRead(employeeId);
        return ResponseEntity.ok().build();
    }
}
