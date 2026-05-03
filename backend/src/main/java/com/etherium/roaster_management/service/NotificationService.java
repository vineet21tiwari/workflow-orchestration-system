package com.etherium.roaster_management.service;

import com.etherium.roaster_management.entity.Notification;
import com.etherium.roaster_management.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    // 1. Get unread notifications for an employee
    public List<Notification> getUnreadNotifications(Long employeeId) {
        return notificationRepository.findByUserIdAndReadStatusFalse(employeeId);
    }

    // 2. Mark notifications as read for an employee
    public void markNotificationsAsRead(Long employeeId) {
        List<Notification> unreadNotifications = notificationRepository.findByUserIdAndReadStatusFalse(employeeId);
        for (Notification notification : unreadNotifications) {
            notification.setReadStatus(true);
            notificationRepository.save(notification);
        }
    }
}
