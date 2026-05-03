package com.etherium.roaster_management.repository;

import com.etherium.roaster_management.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // Find unread notifications for a user (employee)
    List<Notification> findByUserIdAndReadStatusFalse(Long userId);
}
